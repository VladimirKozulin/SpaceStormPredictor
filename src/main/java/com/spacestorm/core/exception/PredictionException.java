package com.spacestorm.core.exception;

/**
 * Исключение, возникающее при ошибках в процессе предсказания солнечных бурь.
 * 
 * Это исключение выбрасывается когда:
 * - Недостаточно данных для выполнения точного прогноза
 * - Данные от спутников содержат аномальные значения
 * - Квантово-вдохновленный алгоритм не может сойтись к решению
 * - Произошла ошибка в математических вычислениях
 * 
 * @author Vladimir Kozulin
 * @version 1.0.0
 * 
 */
public class PredictionException extends SpaceStormException {

    /**
     * Создает исключение с описанием проблемы при предсказании.
     * 
     * @param message описание ошибки предсказания
     */
    public PredictionException(String message) {
        super(message, "PREDICTION_ERROR");
    }

    /**
     * Создает исключение с описанием проблемы и исходной причиной.
     * 
     * @param message описание ошибки предсказания
     * @param cause исходное исключение
     */
    public PredictionException(String message, Throwable cause) {
        super(message, "PREDICTION_ERROR", cause);
    }
}
