package com.spacestorm.core.exception;

/**
 * Исключение, возникающее при ошибках получения данных от спутников и источников космической погоды.
 * 
 * Это исключение выбрасывается когда:
 * - Источник данных (NOAA, NASA) недоступен
 * - Превышен таймаут при запросе данных
 * - Получен некорректный формат данных (невалидный JSON)
 * - Все резервные источники данных недоступны
 * 
 * @author Vladimir Kozulin
 * @version 1.0.0
 * 
 */
public class DataFetchException extends SpaceStormException {

    /**
     * URL источника данных, при обращении к которому произошла ошибка.
     */
    private final String sourceUrl;

    /**
     * Создает исключение с описанием проблемы при получении данных.
     * 
     * @param message описание ошибки
     * @param sourceUrl URL источника данных
     */
    public DataFetchException(String message, String sourceUrl) {
        super(message, "DATA_FETCH_ERROR");
        this.sourceUrl = sourceUrl;
    }

    /**
     * Создает исключение с описанием проблемы и исходной причиной.
     * 
     * @param message описание ошибки
     * @param sourceUrl URL источника данных
     * @param cause исходное исключение
     */
    public DataFetchException(String message, String sourceUrl, Throwable cause) {
        super(message, "DATA_FETCH_ERROR", cause);
        this.sourceUrl = sourceUrl;
    }

    /**
     * Возвращает URL источника данных, при обращении к которому произошла ошибка.
     * 
     * @return URL источника данных
     */
    public String getSourceUrl() {
        return sourceUrl;
    }
}
