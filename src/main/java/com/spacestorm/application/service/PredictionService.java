package com.spacestorm.application.service;

import com.spacestorm.core.exception.PredictionException;
import com.spacestorm.core.prediction.QuantumInspiredStormPredictor;
import com.spacestorm.data.model.SolarData;
import com.spacestorm.data.model.StormPrediction;
import com.spacestorm.data.sources.SpaceWeatherDataFetcher;
import com.spacestorm.infrastructure.logging.PredictionLogger;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Сервис для управления предсказаниями солнечных бурь.
 * 
 * Этот сервис отвечает за:
 * - Периодическое обновление данных от спутников
 * - Выполнение предсказаний по расписанию
 * - Кэширование последнего прогноза
 * - Уведомление о критических событиях
 * 
 * Сервис работает в фоновом режиме и автоматически обновляет прогнозы
 * каждые 10 секунд (настраивается в application.properties).
 * 
 * @author Vladimir Kozulin
 * @version 1.0.0
 * 
 */
@Service
public class PredictionService {

    private static final Logger logger = LoggerFactory.getLogger(PredictionService.class);

    private final QuantumInspiredStormPredictor predictor;
    private final SpaceWeatherDataFetcher dataFetcher;
    private final PredictionLogger predictionLogger;

    /**
     * Последний выполненный прогноз.
     * Используется AtomicReference для потокобезопасности.
     */
    private final AtomicReference<StormPrediction> latestPrediction = new AtomicReference<>();

    /**
     * Последние полученные данные о солнечной активности.
     */
    private final AtomicReference<SolarData> latestSolarData = new AtomicReference<>();

    /**
     * Счетчик успешных прогнозов.
     */
    private long successfulPredictions = 0;

    /**
     * Счетчик неудачных прогнозов.
     */
    private long failedPredictions = 0;

    /**
     * Конструктор с внедрением зависимостей.
     * 
     * @param predictor квантово-вдохновленный предсказатель
     * @param dataFetcher загрузчик данных от спутников
     * @param predictionLogger логгер для записи прогнозов
     */
    @Autowired
    public PredictionService(QuantumInspiredStormPredictor predictor,
                            SpaceWeatherDataFetcher dataFetcher,
                            PredictionLogger predictionLogger) {
        this.predictor = predictor;
        this.dataFetcher = dataFetcher;
        this.predictionLogger = predictionLogger;
        logger.info("✓ PredictionService инициализирован");
    }

    /**
     * Периодически обновляет прогноз солнечной бури.
     * 
     * Метод вызывается автоматически каждые 10 секунд (настраивается через
     * spacestorm.predictor.update-interval в application.properties).
     * 
     * Алгоритм работы:
     * 1. Получает свежие данные от спутников
     * 2. Выполняет предсказание
     * 3. Сохраняет результат в кэш
     * 4. Проверяет необходимость отправки предупреждения
     * 5. Логирует результаты
     */
    @Scheduled(fixedDelayString = "${spacestorm.predictor.update-interval:10000}")
    public void updatePrediction() {
        try {
            logger.debug("→ Начало обновления прогноза...");

            // Шаг 1: Получаем свежие данные от спутников
            SolarData solarData = dataFetcher.fetchAllData();
            latestSolarData.set(solarData);
            logger.debug("  Данные от спутников получены");
            
            // Логируем полученные данные
            predictionLogger.logSolarData(solarData);

            // Шаг 2: Выполняем предсказание
            StormPrediction prediction = predictor.predictStormProbability(solarData);
            latestPrediction.set(prediction);
            successfulPredictions++;

            logger.info("✓ Прогноз обновлен: вероятность={:.1f}%, уровень={}",
                       prediction.getProbability(),
                       prediction.getStormLevel().getRussianName());
            
            // Логируем прогноз
            predictionLogger.logPrediction(prediction, solarData);

            // Шаг 3: Проверяем необходимость предупреждения
            if (prediction.requiresAlert()) {
                sendAlert(prediction);
            }
            
            // Шаг 4: Периодически логируем статистику (каждые 100 прогнозов)
            if (successfulPredictions % 100 == 0) {
                predictionLogger.logStatistics(
                    successfulPredictions + failedPredictions,
                    successfulPredictions,
                    failedPredictions
                );
            }

        } catch (PredictionException e) {
            failedPredictions++;
            logger.error("✗ Ошибка при обновлении прогноза: {}", e.getMessage());
        } catch (Exception e) {
            failedPredictions++;
            logger.error("✗ Неожиданная ошибка при обновлении прогноза", e);
        }
    }

    /**
     * Возвращает последний выполненный прогноз.
     * 
     * @return Optional с последним прогнозом или empty если прогноз еще не выполнялся
     */
    public Optional<StormPrediction> getLatestPrediction() {
        return Optional.ofNullable(latestPrediction.get());
    }

    /**
     * Возвращает последние полученные данные о солнечной активности.
     * 
     * @return Optional с последними данными или empty если данные еще не получались
     */
    public Optional<SolarData> getLatestSolarData() {
        return Optional.ofNullable(latestSolarData.get());
    }

    /**
     * Выполняет немедленное обновление прогноза (вне расписания).
     * 
     * Используется для ручного обновления через API или при запуске приложения.
     * 
     * @return новый прогноз
     * @throws PredictionException если не удалось выполнить прогноз
     */
    public StormPrediction forceUpdate() throws PredictionException {
        logger.info("→ Принудительное обновление прогноза...");
        updatePrediction();
        return latestPrediction.get();
    }

    /**
     * Возвращает статистику работы сервиса.
     * 
     * @return строка со статистикой
     */
    public String getStatistics() {
        long total = successfulPredictions + failedPredictions;
        double successRate = total > 0 ? (successfulPredictions * 100.0 / total) : 0.0;

        return String.format(
            "Статистика PredictionService:\n" +
            "  Всего прогнозов: %d\n" +
            "  Успешных: %d\n" +
            "  Неудачных: %d\n" +
            "  Процент успеха: %.1f%%",
            total, successfulPredictions, failedPredictions, successRate
        );
    }

    /**
     * Отправляет предупреждение о критической солнечной буре.
     * 
     * В текущей версии только логирует предупреждение.
     * В будущих версиях может отправлять:
     * - Email уведомления
     * - SMS сообщения
     * - Push уведомления
     * - Webhook вызовы
     * 
     * @param prediction прогноз, требующий предупреждения
     */
    private void sendAlert(StormPrediction prediction) {
        logger.warn("⚠️  КРИТИЧЕСКОЕ ПРЕДУПРЕЖДЕНИЕ!");
        logger.warn("   Вероятность бури: {:.1f}%", prediction.getProbability());
        logger.warn("   Уровень опасности: {}", prediction.getStormLevel().getRussianName());
        logger.warn("   Описание: {}", prediction.getDescription());

        if (prediction.getExpectedStormTime() != null) {
            logger.warn("   Ожидаемое время: {}", prediction.getExpectedStormTime());
        }
        
        // Логируем предупреждение в отдельный файл
        predictionLogger.logAlert(prediction);

    }
}
