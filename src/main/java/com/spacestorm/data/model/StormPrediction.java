package com.spacestorm.data.model;

import java.time.Instant;
import java.util.Objects;

/**
 * Модель результата предсказания солнечной бури.
 * 
 * Содержит вероятность возникновения геомагнитной бури, уровень опасности,
 * временные рамки и дополнительную информацию для принятия решений.
 * 
 * @author Vladimir Kozulin
 * @version 1.0.0
 * 
 */
public class StormPrediction {

    /**
     * Временная метка создания прогноза (UTC).
     */
    private final Instant predictionTime;

    /**
     * Вероятность возникновения солнечной бури в процентах (0-100).
     * Рассчитывается квантово-вдохновленным алгоритмом на основе всех доступных данных.
     */
    private final double probability;

    /**
     * Уровень опасности прогнозируемой бури.
     */
    private final StormLevel stormLevel;

    /**
     * Ожидаемое время начала бури (UTC).
     * null если буря не ожидается или время невозможно определить.
     */
    private final Instant expectedStormTime;

    /**
     * Ожидаемая продолжительность бури в часах.
     * 0 если буря не ожидается.
     */
    private final int expectedDurationHours;

    /**
     * Уровень достоверности прогноза (0-1).
     * Зависит от качества и полноты входных данных.
     * Значения > 0.8 считаются высокодостоверными.
     */
    private final double confidence;

    /**
     * Текстовое описание прогноза на русском языке.
     * Содержит рекомендации для операторов спутников и энергосистем.
     */
    private final String description;

    /**
     * Конструктор для создания полного прогноза солнечной бури.
     * 
     * @param predictionTime временная метка создания прогноза
     * @param probability вероятность бури (0-100)
     * @param stormLevel уровень опасности
     * @param expectedStormTime ожидаемое время начала бури
     * @param expectedDurationHours ожидаемая продолжительность (часы)
     * @param confidence уровень достоверности (0-1)
     * @param description текстовое описание прогноза
     */
    public StormPrediction(Instant predictionTime, double probability, StormLevel stormLevel,
                          Instant expectedStormTime, int expectedDurationHours,
                          double confidence, String description) {
        this.predictionTime = predictionTime;
        this.probability = probability;
        this.stormLevel = stormLevel;
        this.expectedStormTime = expectedStormTime;
        this.expectedDurationHours = expectedDurationHours;
        this.confidence = confidence;
        this.description = description;
    }

    // Геттеры

    public Instant getPredictionTime() {
        return predictionTime;
    }

    public double getProbability() {
        return probability;
    }

    public StormLevel getStormLevel() {
        return stormLevel;
    }

    public Instant getExpectedStormTime() {
        return expectedStormTime;
    }

    public int getExpectedDurationHours() {
        return expectedDurationHours;
    }

    public double getConfidence() {
        return confidence;
    }

    public String getDescription() {
        return description;
    }

    /**
     * Проверяет, требуется ли немедленное предупреждение операторов.
     * Предупреждение требуется при высокой вероятности сильной бури.
     * 
     * @return true если требуется предупреждение
     */
    public boolean requiresAlert() {
        return probability > 70 && (stormLevel == StormLevel.SEVERE || stormLevel == StormLevel.EXTREME);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        StormPrediction that = (StormPrediction) o;
        return Double.compare(probability, that.probability) == 0 &&
               expectedDurationHours == that.expectedDurationHours &&
               Double.compare(confidence, that.confidence) == 0 &&
               Objects.equals(predictionTime, that.predictionTime) &&
               stormLevel == that.stormLevel &&
               Objects.equals(expectedStormTime, that.expectedStormTime) &&
               Objects.equals(description, that.description);
    }

    @Override
    public int hashCode() {
        return Objects.hash(predictionTime, probability, stormLevel, expectedStormTime,
                          expectedDurationHours, confidence, description);
    }

    @Override
    public String toString() {
        return "StormPrediction{" +
               "predictionTime=" + predictionTime +
               ", probability=" + probability +
               "%, stormLevel=" + stormLevel +
               ", expectedStormTime=" + expectedStormTime +
               ", expectedDurationHours=" + expectedDurationHours +
               ", confidence=" + confidence +
               ", description='" + description + '\'' +
               '}';
    }

    /**
     * Уровни опасности геомагнитной бури.
     * Основаны на шкале NOAA Space Weather Scale.
     */
    public enum StormLevel {
        /**
         * Нет бури - спокойные геомагнитные условия (Kp < 5).
         */
        NONE("Нет бури", 0),

        /**
         * Слабая буря - незначительные флуктуации энергосистем (Kp = 5).
         */
        MINOR("Слабая", 1),

        /**
         * Умеренная буря - возможны проблемы с высокоширотными энергосистемами (Kp = 6).
         */
        MODERATE("Умеренная", 2),

        /**
         * Сильная буря - требуются корректировки напряжения, возможны проблемы со спутниками (Kp = 7).
         */
        STRONG("Сильная", 3),

        /**
         * Серьезная буря - широкомасштабные проблемы с энергосистемами и спутниками (Kp = 8).
         */
        SEVERE("Серьезная", 4),

        /**
         * Экстремальная буря - возможны отключения энергосистем, повреждения трансформаторов (Kp = 9).
         */
        EXTREME("Экстремальная", 5);

        private final String russianName;
        private final int severity;

        StormLevel(String russianName, int severity) {
            this.russianName = russianName;
            this.severity = severity;
        }

        public String getRussianName() {
            return russianName;
        }

        public int getSeverity() {
            return severity;
        }

        /**
         * Определяет уровень бури по значению Kp-индекса.
         * 
         * @param kpIndex значение Kp-индекса (0-9)
         * @return соответствующий уровень бури
         */
        public static StormLevel fromKpIndex(double kpIndex) {
            if (kpIndex < 5) return NONE;
            if (kpIndex < 6) return MINOR;
            if (kpIndex < 7) return MODERATE;
            if (kpIndex < 8) return STRONG;
            if (kpIndex < 9) return SEVERE;
            return EXTREME;
        }
    }
}
