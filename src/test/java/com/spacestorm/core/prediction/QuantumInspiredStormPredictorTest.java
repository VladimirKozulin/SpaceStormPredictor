package com.spacestorm.core.prediction;

import com.spacestorm.core.exception.PredictionException;
import com.spacestorm.data.model.SolarData;
import com.spacestorm.data.model.StormPrediction;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Тесты для квантово-вдохновленного предсказателя солнечных бурь.
 * 
 * Проверяет корректность работы алгоритма предсказания в различных сценариях:
 * - Спокойные геомагнитные условия
 * - Слабая солнечная активность
 * - Умеренная солнечная активность
 * - Сильная солнечная буря
 * - Экстремальная солнечная буря
 * - Обработка невалидных данных
 * 
 * @author Vladimir Kozulin
 * @version 1.0.0
 * 
 */
class QuantumInspiredStormPredictorTest {

    private QuantumInspiredStormPredictor predictor;

    @BeforeEach
    void setUp() {
        predictor = new QuantumInspiredStormPredictor();
    }

    @Test
    @DisplayName("Тест: Спокойные геомагнитные условия")
    void testCalmConditions() throws PredictionException {
        // Создаем данные для спокойных условий
        SolarData calmData = new SolarData(
            Instant.now(),
            1e-8,      // Фоновый уровень рентгеновского излучения
            350.0,     // Низкая скорость солнечного ветра
            5.0,       // Низкая плотность
            80000.0,   // Нормальная температура
            2.0,       // Положительное Bz (безопасно)
            1.5,       // Низкий Kp-индекс
            0.0,       // Нет CME
            false
        );

        StormPrediction prediction = predictor.predictStormProbability(calmData);

        assertNotNull(prediction);
        assertTrue(prediction.getProbability() < 30.0, 
                  "Вероятность бури должна быть низкой при спокойных условиях");
        assertEquals(StormPrediction.StormLevel.NONE, prediction.getStormLevel(),
                    "Уровень бури должен быть NONE");
        assertTrue(prediction.getConfidence() > 0.5,
                  "Достоверность прогноза должна быть выше 50%");
    }

    @Test
    @DisplayName("Тест: Умеренная солнечная активность")
    void testModerateActivity() throws PredictionException {
        // Создаем данные для умеренной активности
        SolarData moderateData = new SolarData(
            Instant.now(),
            5e-6,      // C-класс вспышка
            500.0,     // Повышенная скорость солнечного ветра
            12.0,      // Повышенная плотность
            150000.0,  // Повышенная температура
            -8.0,      // Отрицательное Bz (опасно)
            5.5,       // Умеренный Kp-индекс
            800.0,     // Медленный CME
            true
        );

        StormPrediction prediction = predictor.predictStormProbability(moderateData);

        assertNotNull(prediction);
        assertTrue(prediction.getProbability() >= 30.0 && prediction.getProbability() < 70.0,
                  "Вероятность бури должна быть умеренной");
        assertTrue(prediction.getStormLevel().getSeverity() >= 1,
                  "Уровень бури должен быть как минимум MINOR");
    }

    @Test
    @DisplayName("Тест: Сильная солнечная буря")
    void testStrongStorm() throws PredictionException {
        // Создаем данные для сильной бури
        SolarData strongData = new SolarData(
            Instant.now(),
            2e-5,      // M-класс вспышка
            700.0,     // Высокая скорость солнечного ветра
            25.0,      // Высокая плотность
            200000.0,  // Высокая температура
            -15.0,     // Сильное отрицательное Bz
            7.5,       // Высокий Kp-индекс
            1500.0,    // Быстрый CME
            true
        );

        StormPrediction prediction = predictor.predictStormProbability(strongData);

        assertNotNull(prediction);
        assertTrue(prediction.getProbability() >= 65.0,
                  "Вероятность бури должна быть высокой");
        assertTrue(prediction.getStormLevel().getSeverity() >= 3,
                  "Уровень бури должен быть как минимум STRONG");
        assertNotNull(prediction.getExpectedStormTime(),
                     "Должно быть указано ожидаемое время бури");
    }

    @Test
    @DisplayName("Тест: Экстремальная солнечная буря")
    void testExtremeStorm() throws PredictionException {
        // Создаем данные для экстремальной бури
        SolarData extremeData = new SolarData(
            Instant.now(),
            1.5e-4,    // X-класс вспышка
            1000.0,    // Очень высокая скорость солнечного ветра
            50.0,      // Очень высокая плотность
            300000.0,  // Очень высокая температура
            -25.0,     // Экстремальное отрицательное Bz
            9.0,       // Максимальный Kp-индекс
            2500.0,    // Очень быстрый CME
            true
        );

        StormPrediction prediction = predictor.predictStormProbability(extremeData);

        assertNotNull(prediction);
        assertTrue(prediction.getProbability() >= 85.0,
                  "Вероятность бури должна быть очень высокой");
        assertTrue(prediction.getStormLevel() == StormPrediction.StormLevel.SEVERE ||
                  prediction.getStormLevel() == StormPrediction.StormLevel.EXTREME,
                  "Уровень бури должен быть SEVERE или EXTREME");
        assertTrue(prediction.requiresAlert(),
                  "Должно требоваться предупреждение");
    }

    @Test
    @DisplayName("Тест: Обработка null данных")
    void testNullData() {
        assertThrows(PredictionException.class, () -> {
            predictor.predictStormProbability(null);
        }, "Должно выбрасываться исключение при null данных");
    }

    @Test
    @DisplayName("Тест: Обработка невалидных данных")
    void testInvalidData() {
        // Создаем данные с невалидными значениями
        SolarData invalidData = new SolarData(
            Instant.now(),
            -1.0,      // Отрицательное рентгеновское излучение (невалидно)
            -500.0,    // Отрицательная скорость (невалидно)
            -10.0,     // Отрицательная плотность (невалидно)
            -100000.0, // Отрицательная температура (невалидно)
            0.0,
            -5.0,      // Отрицательный Kp-индекс (невалидно)
            -1000.0,   // Отрицательная скорость CME (невалидно)
            false
        );

        assertThrows(PredictionException.class, () -> {
            predictor.predictStormProbability(invalidData);
        }, "Должно выбрасываться исключение при невалидных данных");
    }

    @Test
    @DisplayName("Тест: Производительность алгоритма")
    void testPerformance() throws PredictionException {
        SolarData testData = new SolarData(
            Instant.now(),
            1e-6, 450.0, 8.0, 120000.0, -5.0, 4.0, 500.0, false
        );

        long startTime = System.nanoTime();
        StormPrediction prediction = predictor.predictStormProbability(testData);
        long endTime = System.nanoTime();

        double elapsedMs = (endTime - startTime) / 1_000_000.0;

        assertNotNull(prediction);
        assertTrue(elapsedMs < 100.0,
                  "Прогноз должен выполняться менее чем за 100ms (текущее время: " + elapsedMs + "ms)");
    }

    @Test
    @DisplayName("Тест: Влияние отрицательного Bz на прогноз")
    void testNegativeBzImpact() throws PredictionException {
        // Тест с положительным Bz
        SolarData positiveBzData = new SolarData(
            Instant.now(),
            1e-6, 450.0, 8.0, 120000.0, 5.0, 3.0, 0.0, false
        );

        // Тест с отрицательным Bz
        SolarData negativeBzData = new SolarData(
            Instant.now(),
            1e-6, 450.0, 8.0, 120000.0, -15.0, 3.0, 0.0, false
        );

        StormPrediction positivePrediction = predictor.predictStormProbability(positiveBzData);
        StormPrediction negativePrediction = predictor.predictStormProbability(negativeBzData);

        assertTrue(negativePrediction.getProbability() > positivePrediction.getProbability(),
                  "Отрицательное Bz должно увеличивать вероятность бури");
    }

    @Test
    @DisplayName("Тест: Влияние CME на прогноз")
    void testCmeImpact() throws PredictionException {
        // Тест без CME
        SolarData noCmeData = new SolarData(
            Instant.now(),
            1e-6, 450.0, 8.0, 120000.0, -5.0, 3.0, 0.0, false
        );

        // Тест с быстрым CME, направленным к Земле
        SolarData withCmeData = new SolarData(
            Instant.now(),
            1e-6, 450.0, 8.0, 120000.0, -5.0, 3.0, 1800.0, true
        );

        StormPrediction noCmePrediction = predictor.predictStormProbability(noCmeData);
        StormPrediction withCmePrediction = predictor.predictStormProbability(withCmeData);

        assertTrue(withCmePrediction.getProbability() > noCmePrediction.getProbability(),
                  "CME, направленный к Земле, должен увеличивать вероятность бури");
    }
}
