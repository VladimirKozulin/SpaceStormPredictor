package com.spacestorm.infrastructure.logging;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.spacestorm.data.model.SolarData;
import com.spacestorm.data.model.StormPrediction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

/**
 * Специализированный логгер для записи прогнозов и данных от спутников.
 * 
 * Этот класс отвечает за структурированное логирование всех прогнозов
 * и данных о солнечной активности в отдельные файлы для последующего анализа.
 * 
 * Логи сохраняются в формате JSON для удобства обработки и анализа.
 * 
 * @author Vladimir Kozulin
 * @version 1.0.0
 * 
 */
@Component
public class PredictionLogger {

    private static final Logger predictionLogger = LoggerFactory.getLogger("com.spacestorm.core.prediction");
    private static final Logger dataLogger = LoggerFactory.getLogger("com.spacestorm.data.sources");
    
    private final ObjectMapper objectMapper;

    /**
     * Конструктор с внедрением ObjectMapper для JSON сериализации.
     * 
     * @param objectMapper Jackson ObjectMapper
     */
    public PredictionLogger(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    /**
     * Логирует выполненный прогноз солнечной бури.
     * 
     * Записывает в лог файл spacestorm-predictions.log структурированную информацию:
     * - Временная метка
     * - Вероятность бури
     * - Уровень опасности
     * - Достоверность прогноза
     * - Ожидаемое время бури
     * - Продолжительность
     * 
     * @param prediction прогноз для логирования
     * @param solarData данные, на основе которых был сделан прогноз
     */
    public void logPrediction(StormPrediction prediction, SolarData solarData) {
        try {
            Map<String, Object> logEntry = new HashMap<>();
            logEntry.put("timestamp", Instant.now().toString());
            logEntry.put("type", "PREDICTION");
            
            // Информация о прогнозе
            Map<String, Object> predictionData = new HashMap<>();
            predictionData.put("predictionTime", prediction.getPredictionTime().toString());
            predictionData.put("probability", prediction.getProbability());
            predictionData.put("stormLevel", prediction.getStormLevel().name());
            predictionData.put("stormLevelRussian", prediction.getStormLevel().getRussianName());
            predictionData.put("confidence", prediction.getConfidence());
            predictionData.put("expectedDurationHours", prediction.getExpectedDurationHours());
            
            if (prediction.getExpectedStormTime() != null) {
                predictionData.put("expectedStormTime", prediction.getExpectedStormTime().toString());
            }
            
            predictionData.put("requiresAlert", prediction.requiresAlert());
            
            logEntry.put("prediction", predictionData);
            
            // Входные данные для прогноза
            Map<String, Object> inputData = new HashMap<>();
            inputData.put("xrayFlux", solarData.getXrayFlux());
            inputData.put("solarWindSpeed", solarData.getSolarWindSpeed());
            inputData.put("solarWindDensity", solarData.getSolarWindDensity());
            inputData.put("magneticFieldBz", solarData.getMagneticFieldBz());
            inputData.put("kpIndex", solarData.getKpIndex());
            inputData.put("cmeSpeed", solarData.getCmeSpeed());
            inputData.put("hasCmeTowardsEarth", solarData.isHasCmeTowardsEarth());
            
            logEntry.put("inputData", inputData);
            
            // Записываем в лог как JSON
            String jsonLog = objectMapper.writeValueAsString(logEntry);
            predictionLogger.info(jsonLog);
            
        } catch (Exception e) {
            predictionLogger.error("Ошибка при логировании прогноза: {}", e.getMessage());
        }
    }

    /**
     * Логирует полученные данные от спутников.
     * 
     * Записывает в лог файл spacestorm-data.log все параметры солнечной активности,
     * полученные от NASA и NOAA в режиме реального времени.
     * 
     * @param solarData данные о солнечной активности
     */
    public void logSolarData(SolarData solarData) {
        try {
            Map<String, Object> logEntry = new HashMap<>();
            logEntry.put("timestamp", Instant.now().toString());
            logEntry.put("type", "SOLAR_DATA");
            
            // Данные о солнечной активности
            Map<String, Object> data = new HashMap<>();
            data.put("dataTimestamp", solarData.getTimestamp().toString());
            data.put("xrayFlux", solarData.getXrayFlux());
            data.put("xrayClass", getXrayClass(solarData.getXrayFlux()));
            data.put("solarWindSpeed", solarData.getSolarWindSpeed());
            data.put("solarWindDensity", solarData.getSolarWindDensity());
            data.put("solarWindTemperature", solarData.getSolarWindTemperature());
            data.put("magneticFieldBz", solarData.getMagneticFieldBz());
            data.put("magneticFieldDirection", solarData.getMagneticFieldBz() >= 0 ? "NORTH" : "SOUTH");
            data.put("kpIndex", solarData.getKpIndex());
            data.put("cmeSpeed", solarData.getCmeSpeed());
            data.put("hasCmeTowardsEarth", solarData.isHasCmeTowardsEarth());
            data.put("isValid", solarData.isValid());
            
            logEntry.put("data", data);
            
            // Записываем в лог как JSON
            String jsonLog = objectMapper.writeValueAsString(logEntry);
            dataLogger.info(jsonLog);
            
        } catch (Exception e) {
            dataLogger.error("Ошибка при логировании данных от спутников: {}", e.getMessage());
        }
    }

    /**
     * Логирует критическое предупреждение о солнечной буре.
     * 
     * Используется когда прогноз требует немедленного оповещения операторов.
     * 
     * @param prediction прогноз, требующий предупреждения
     */
    public void logAlert(StormPrediction prediction) {
        try {
            Map<String, Object> logEntry = new HashMap<>();
            logEntry.put("timestamp", Instant.now().toString());
            logEntry.put("type", "ALERT");
            logEntry.put("severity", "CRITICAL");
            
            Map<String, Object> alertData = new HashMap<>();
            alertData.put("probability", prediction.getProbability());
            alertData.put("stormLevel", prediction.getStormLevel().name());
            alertData.put("description", prediction.getDescription());
            
            if (prediction.getExpectedStormTime() != null) {
                alertData.put("expectedStormTime", prediction.getExpectedStormTime().toString());
            }
            
            logEntry.put("alert", alertData);
            
            String jsonLog = objectMapper.writeValueAsString(logEntry);
            predictionLogger.warn("⚠️ ALERT: {}", jsonLog);
            
        } catch (Exception e) {
            predictionLogger.error("Ошибка при логировании предупреждения: {}", e.getMessage());
        }
    }

    /**
     * Логирует ошибку при получении данных от источника.
     * 
     * @param sourceUrl URL источника данных
     * @param errorMessage сообщение об ошибке
     */
    public void logDataFetchError(String sourceUrl, String errorMessage) {
        try {
            Map<String, Object> logEntry = new HashMap<>();
            logEntry.put("timestamp", Instant.now().toString());
            logEntry.put("type", "DATA_FETCH_ERROR");
            logEntry.put("sourceUrl", sourceUrl);
            logEntry.put("errorMessage", errorMessage);
            
            String jsonLog = objectMapper.writeValueAsString(logEntry);
            dataLogger.error(jsonLog);
            
        } catch (Exception e) {
            dataLogger.error("Ошибка при логировании ошибки получения данных: {}", e.getMessage());
        }
    }

    /**
     * Логирует статистику работы системы.
     * 
     * @param totalPredictions общее количество прогнозов
     * @param successfulPredictions успешных прогнозов
     * @param failedPredictions неудачных прогнозов
     */
    public void logStatistics(long totalPredictions, long successfulPredictions, long failedPredictions) {
        try {
            Map<String, Object> logEntry = new HashMap<>();
            logEntry.put("timestamp", Instant.now().toString());
            logEntry.put("type", "STATISTICS");
            
            Map<String, Object> stats = new HashMap<>();
            stats.put("totalPredictions", totalPredictions);
            stats.put("successfulPredictions", successfulPredictions);
            stats.put("failedPredictions", failedPredictions);
            stats.put("successRate", totalPredictions > 0 ? 
                     (successfulPredictions * 100.0 / totalPredictions) : 0.0);
            
            logEntry.put("statistics", stats);
            
            String jsonLog = objectMapper.writeValueAsString(logEntry);
            predictionLogger.info(jsonLog);
            
        } catch (Exception e) {
            predictionLogger.error("Ошибка при логировании статистики: {}", e.getMessage());
        }
    }

    /**
     * Определяет класс солнечной вспышки по интенсивности рентгеновского излучения.
     * 
     * @param xrayFlux интенсивность рентгеновского излучения (Вт/м²)
     * @return класс вспышки (A, B, C, M, X)
     */
    private String getXrayClass(double xrayFlux) {
        if (xrayFlux >= 1e-4) return "X";
        if (xrayFlux >= 1e-5) return "M";
        if (xrayFlux >= 1e-6) return "C";
        if (xrayFlux >= 1e-7) return "B";
        return "A";
    }
}
