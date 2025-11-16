# SpaceStormPredictor - Dockerfile
# Многоэтапная сборка для оптимизации размера образа

# ============================================
# Этап 1: Сборка приложения
# ============================================
FROM maven:3.9-eclipse-temurin-21 AS builder

LABEL stage=builder

WORKDIR /build

# Копируем pom.xml и загружаем зависимости (кэшируется Docker)
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Копируем исходный код
COPY src ./src

# Собираем приложение (пропускаем тесты для ускорения)
RUN mvn clean package -DskipTests -B

# ============================================
# Этап 2: Финальный образ
# ============================================
FROM eclipse-temurin:21-jre-alpine

# Метаданные образа
LABEL maintainer="SpaceStormPredictor Team"
LABEL description="Система real-time предсказания солнечных бурь с квантово-вдохновленными алгоритмами"
LABEL version="1.0.0"
LABEL java.version="21"

# Устанавливаем curl для health check
RUN apk add --no-cache curl

WORKDIR /app

# Создаем директорию для логов
RUN mkdir -p /app/logs

# Копируем JAR из builder этапа
COPY --from=builder /build/target/space-storm-predictor-1.0.0.jar app.jar

# Создаем непривилегированного пользователя
RUN addgroup -g 1000 spacestorm && \
    adduser -D -u 1000 -G spacestorm spacestorm && \
    chown -R spacestorm:spacestorm /app

# Переключаемся на непривилегированного пользователя
USER spacestorm

# Открываем порт приложения
EXPOSE 8080

# Health check для проверки работоспособности
HEALTHCHECK --interval=30s --timeout=10s --start-period=60s --retries=3 \
    CMD curl -f http://localhost:8080/api/health || exit 1

# Переменные окружения по умолчанию
ENV JAVA_OPTS="-XX:+UseZGC -XX:+UseStringDeduplication -Xms256m -Xmx512m" \
    SERVER_PORT=8080 \
    LOGGING_LEVEL_ROOT=INFO \
    LOGGING_LEVEL_COM_SPACESTORM=DEBUG

# Запуск приложения
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
