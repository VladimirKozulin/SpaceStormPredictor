package com.spacestorm.core.exception;

/**
 * Базовый класс для всех исключений в системе SpaceStormPredictor.
 * 
 * Все специфичные исключения приложения должны наследоваться от этого класса
 * для обеспечения единообразной обработки ошибок и логирования. Это позволяет
 * централизованно управлять обработкой исключений через Spring @ControllerAdvice.
 * 
 * Класс является checked exception, что заставляет разработчиков явно обрабатывать
 * потенциальные ошибки при работе с критически важными операциями предсказания
 * солнечных бурь.
 * 
 * @author Vladimir Kozulin
 * @version 1.0.0
 * 
 */
public class SpaceStormException extends Exception {

    /**
     * Код ошибки для категоризации исключений.
     * Используется для логирования и мониторинга системы.
     */
    private final String errorCode;

    /**
     * Создает новое исключение с указанным сообщением.
     * 
     * @param message описание ошибки на русском языке
     */
    public SpaceStormException(String message) {
        super(message);
        this.errorCode = "GENERAL_ERROR";
    }

    /**
     * Создает новое исключение с указанным сообщением и кодом ошибки.
     * 
     * @param message описание ошибки на русском языке
     * @param errorCode уникальный код ошибки для категоризации
     */
    public SpaceStormException(String message, String errorCode) {
        super(message);
        this.errorCode = errorCode;
    }

    /**
     * Создает новое исключение с указанным сообщением и причиной.
     * 
     * @param message описание ошибки на русском языке
     * @param cause исходное исключение, вызвавшее эту ошибку
     */
    public SpaceStormException(String message, Throwable cause) {
        super(message, cause);
        this.errorCode = "GENERAL_ERROR";
    }

    /**
     * Создает новое исключение с полным набором параметров.
     * 
     * @param message описание ошибки на русском языке
     * @param errorCode уникальный код ошибки для категоризации
     * @param cause исходное исключение, вызвавшее эту ошибку
     */
    public SpaceStormException(String message, String errorCode, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
    }

    /**
     * Возвращает код ошибки для категоризации исключения.
     * 
     * @return код ошибки
     */
    public String getErrorCode() {
        return errorCode;
    }
}
