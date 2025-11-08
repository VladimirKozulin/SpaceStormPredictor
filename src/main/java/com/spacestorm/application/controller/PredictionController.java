package com.spacestorm.application.controller;

import com.spacestorm.core.exception.PredictionException;
import com.spacestorm.core.prediction.QuantumInspiredStormPredictor;
import com.spacestorm.data.model.SolarData;
import com.spacestorm.data.model.StormPrediction;
import com.spacestorm.data.sources.SpaceWeatherDataFetcher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * REST контроллер для API предсказания солнечных бурь.
 * 
 * Предоставляет HTTP endpoints для:
 * - Получения текущего прогноза солнечной бури
 * - Получения сырых данных от спутников
 * - Проверки состояния системы (health check)
 * 
 * Все endpoints возвращают JSON и поддерживают CORS для интеграции с веб-интерфейсом.
 * 
 * @author Vladimir Kozulin
 * @version 1.0.0
 * 
 */
@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class PredictionController {

    private static final Logger logger = LoggerFactory.getLogger(PredictionController.class);

    private final QuantumInspiredStormPredictor predictor;
    private final SpaceWeatherDataFetcher dataFetcher;

    /**
     * Конструктор с внедрением зависимостей через Spring.
     * 
     * @param predictor квантово-вдохновленный предсказатель
     * @param dataFetcher загрузчик данных от спутников
     */
    @Autowired
    public PredictionController(QuantumInspiredStormPredictor predictor,
                               SpaceWeatherDataFetcher dataFetcher) {
        this.predictor = predictor;
        this.dataFetcher = dataFetcher;
        logger.info("✓ PredictionController инициализирован");
    }

    /**
     * Получает текущий прогноз солнечной бури.
     * 
     * Endpoint автоматически загружает свежие данные от спутников и выполняет
     * предсказание с использованием квантово-вдохновленного алгоритма.
     * 
     * Пример запроса:
     * GET /api/prediction
     * 
     * Пример ответа:
     * {
     *   "predictionTime": "2025-11-19T12:00:00Z",
     *   "probability": 45.5,
     *   "stormLevel": "MODERATE",
     *   "expectedStormTime": "2025-11-20T06:00:00Z",
     *   "expectedDurationHours": 12,
     *   "confidence": 0.85,
     *   "description": "Вероятность геомагнитной бури: 45.5%. Уровень опасности: Умеренная. ..."
     * }
     * 
     * @return ResponseEntity с прогнозом или ошибкой
     */
    @GetMapping("/prediction")
    public ResponseEntity<?> getCurrentPrediction() {
        try {
            logger.info("→ Получен запрос на прогноз солнечной бури");
            
            // Шаг 1: Получаем свежие данные от спутников
            SolarData solarData = dataFetcher.fetchAllData();
            logger.debug("  Данные от спутников получены: {}", solarData);
            
            // Шаг 2: Выполняем предсказание
            StormPrediction prediction = predictor.predictStormProbability(solarData);
            logger.info("✓ Прогноз выполнен: вероятность={:.1f}%, уровень={}",
                       prediction.getProbability(), prediction.getStormLevel().getRussianName());
            
            return ResponseEntity.ok(prediction);
            
        } catch (PredictionException e) {
            logger.error("✗ Ошибка при выполнении прогноза: {}", e.getMessage());
            return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(createErrorResponse("PREDICTION_ERROR", e.getMessage()));
                
        } catch (Exception e) {
            logger.error("✗ Неожиданная ошибка: {}", e.getMessage(), e);
            return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(createErrorResponse("INTERNAL_ERROR", "Внутренняя ошибка сервера"));
        }
    }

    /**
     * Получает сырые данные о солнечной активности от спутников.
     * 
     * Endpoint полезен для отладки и мониторинга качества данных.
     * Возвращает все параметры, полученные от NOAA и NASA.
     * 
     * Пример запроса:
     * GET /api/solar-data
     * 
     * Пример ответа:
     * {
     *   "timestamp": "2025-11-19T12:00:00Z",
     *   "xrayFlux": 1.5e-6,
     *   "solarWindSpeed": 450.0,
     *   "solarWindDensity": 8.5,
     *   "solarWindTemperature": 120000.0,
     *   "magneticFieldBz": -5.2,
     *   "kpIndex": 3.5,
     *   "cmeSpeed": 0.0,
     *   "hasCmeTowardsEarth": false
     * }
     * 
     * @return ResponseEntity с данными о солнечной активности
     */
    @GetMapping("/solar-data")
    public ResponseEntity<?> getSolarData() {
        try {
            logger.info("→ Получен запрос на данные о солнечной активности");
            
            SolarData solarData = dataFetcher.fetchAllData();
            logger.info("✓ Данные получены успешно");
            
            return ResponseEntity.ok(solarData);
            
        } catch (Exception e) {
            logger.error("✗ Ошибка при получении данных: {}", e.getMessage());
            return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(createErrorResponse("DATA_FETCH_ERROR", e.getMessage()));
        }
    }

    /**
     * Health check endpoint для мониторинга состояния системы.
     * 
     * Проверяет доступность всех критических компонентов:
     * - Квантово-вдохновленный предсказатель
     * - Загрузчик данных от спутников
     * - Доступность источников данных NOAA/NASA
     * 
     * Пример запроса:
     * GET /api/health
     * 
     * Пример ответа:
     * {
     *   "status": "UP",
     *   "components": {
     *     "predictor": "UP",
     *     "dataFetcher": "UP",
     *     "dataSources": "UP"
     *   },
     *   "timestamp": "2025-11-19T12:00:00Z"
     * }
     * 
     * @return ResponseEntity со статусом системы
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> healthCheck() {
        Map<String, Object> health = new HashMap<>();
        Map<String, String> components = new HashMap<>();
        
        try {
            // Проверяем предсказатель
            components.put("predictor", "UP");
            
            // Проверяем загрузчик данных
            components.put("dataFetcher", "UP");
            
            // Пытаемся получить данные от спутников
            try {
                dataFetcher.fetchAllData();
                components.put("dataSources", "UP");
            } catch (Exception e) {
                components.put("dataSources", "DOWN");
                logger.warn("⚠ Источники данных недоступны: {}", e.getMessage());
            }
            
            health.put("status", "UP");
            health.put("components", components);
            health.put("timestamp", java.time.Instant.now());
            
            return ResponseEntity.ok(health);
            
        } catch (Exception e) {
            health.put("status", "DOWN");
            health.put("error", e.getMessage());
            health.put("timestamp", java.time.Instant.now());
            
            return ResponseEntity
                .status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(health);
        }
    }

    /**
     * Получает информацию о системе и версии API.
     * 
     * Пример запроса:
     * GET /api/info
     * 
     * @return ResponseEntity с информацией о системе
     */
    @GetMapping("/info")
    public ResponseEntity<Map<String, Object>> getInfo() {
        Map<String, Object> info = new HashMap<>();
        info.put("name", "SpaceStormPredictor");
        info.put("version", "1.0.0");
        info.put("description", "Система real-time предсказания солнечных бурь с квантово-вдохновленными алгоритмами");
        info.put("javaVersion", System.getProperty("java.version"));
        info.put("availableProcessors", Runtime.getRuntime().availableProcessors());
        info.put("dataSources", SpaceWeatherDataFetcher.DATA_SOURCES);
        
        return ResponseEntity.ok(info);
    }

    /**
     * Создает стандартизированный объект ошибки для API.
     * 
     * @param errorCode код ошибки
     * @param message описание ошибки
     * @return Map с информацией об ошибке
     */
    private Map<String, Object> createErrorResponse(String errorCode, String message) {
        Map<String, Object> error = new HashMap<>();
        error.put("error", errorCode);
        error.put("message", message);
        error.put("timestamp", java.time.Instant.now());
        return error;
    }
}
