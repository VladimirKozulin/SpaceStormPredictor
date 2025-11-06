package com.spacestorm.application.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Конфигурация Spring приложения SpaceStormPredictor.
 * 
 * Настраивает:
 * - CORS для веб-интерфейса
 * - Jackson для JSON сериализации
 * - Кэширование
 * - Асинхронное выполнение
 * - Планировщик задач
 * 
 * @author Vladimir Kozulin
 * @version 1.0.0
 * 
 */
@Configuration
@EnableAsync
@EnableScheduling
public class ApplicationConfig implements WebMvcConfigurer {

    /**
     * Настраивает CORS для разрешения запросов от веб-интерфейса.
     * 
     * Разрешает:
     * - Все origins (для разработки, в продакшене следует ограничить)
     * - GET, POST, PUT, DELETE методы
     * - Все заголовки
     * 
     * @param registry реестр CORS конфигураций
     */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOrigins("*")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .maxAge(3600);
    }

    /**
     * Создает и настраивает ObjectMapper для JSON сериализации.
     * 
     * Настройки:
     * - Поддержка Java 8 Date/Time API (Instant, LocalDateTime и т.д.)
     * - Форматирование дат как ISO-8601 строк (не timestamps)
     * - Красивое форматирование JSON (с отступами)
     * - Игнорирование null значений
     * 
     * @return настроенный ObjectMapper
     */
    @Bean
    public ObjectMapper objectMapper() {
        ObjectMapper mapper = new ObjectMapper();
        
        // Регистрируем модуль для работы с Java 8 Date/Time API
        mapper.registerModule(new JavaTimeModule());
        
        // Форматируем даты как строки ISO-8601, а не timestamps
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        
        // Красивое форматирование JSON
        mapper.enable(SerializationFeature.INDENT_OUTPUT);
        
        return mapper;
    }
}
