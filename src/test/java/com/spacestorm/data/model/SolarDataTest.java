package com.spacestorm.data.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Тесты для модели данных о солнечной активности.
 * 
 * @author Vladimir Kozulin
 * @version 1.0.0
 * 
 */
class SolarDataTest {

    @Test
    @DisplayName("Тест: Создание валидных данных")
    void testValidData() {
        SolarData data = new SolarData(
            Instant.now(),
            1e-6,      // X-ray flux
            450.0,     // Solar wind speed
            8.0,       // Solar wind density
            120000.0,  // Solar wind temperature
            -5.0,      // Magnetic Bz
            3.5,       // Kp-index
            500.0,     // CME speed
            false
        );

        assertTrue(data.isValid(), "Данные должны быть валидными");
        assertNotNull(data.getTimestamp());
        assertEquals(1e-6, data.getXrayFlux());
        assertEquals(450.0, data.getSolarWindSpeed());
    }

    @Test
    @DisplayName("Тест: Невалидные данные - отрицательная скорость")
    void testInvalidNegativeSpeed() {
        SolarData data = new SolarData(
            Instant.now(),
            1e-6,
            -450.0,    // Отрицательная скорость (невалидно)
            8.0,
            120000.0,
            -5.0,
            3.5,
            0.0,
            false
        );

        assertFalse(data.isValid(), "Данные с отрицательной скоростью должны быть невалидными");
    }

    @Test
    @DisplayName("Тест: Невалидные данные - Kp-индекс вне диапазона")
    void testInvalidKpIndex() {
        SolarData data = new SolarData(
            Instant.now(),
            1e-6,
            450.0,
            8.0,
            120000.0,
            -5.0,
            15.0,      // Kp > 9 (невалидно)
            0.0,
            false
        );

        assertFalse(data.isValid(), "Данные с Kp > 9 должны быть невалидными");
    }

    @Test
    @DisplayName("Тест: Экстремальные но валидные значения")
    void testExtremeButValidValues() {
        SolarData data = new SolarData(
            Instant.now(),
            1e-4,      // X-класс вспышка
            2000.0,    // Очень высокая скорость
            100.0,     // Очень высокая плотность
            500000.0,  // Очень высокая температура
            -30.0,     // Экстремальное Bz
            9.0,       // Максимальный Kp
            3000.0,    // Очень быстрый CME
            true
        );

        assertTrue(data.isValid(), "Экстремальные но физически возможные значения должны быть валидными");
    }

    @Test
    @DisplayName("Тест: Граничные значения")
    void testBoundaryValues() {
        // Минимальные значения
        SolarData minData = new SolarData(
            Instant.now(),
            0.0, 0.0, 0.0, 0.0, -100.0, 0.0, 0.0, false
        );
        assertTrue(minData.isValid(), "Минимальные значения должны быть валидными");

        // Максимальные значения
        SolarData maxData = new SolarData(
            Instant.now(),
            1.0, 3000.0, 1000.0, 1000000.0, 100.0, 9.0, 5000.0, true
        );
        assertTrue(maxData.isValid(), "Максимальные значения должны быть валидными");
    }

    @Test
    @DisplayName("Тест: Equals и HashCode")
    void testEqualsAndHashCode() {
        Instant now = Instant.now();
        
        SolarData data1 = new SolarData(
            now, 1e-6, 450.0, 8.0, 120000.0, -5.0, 3.5, 500.0, false
        );
        
        SolarData data2 = new SolarData(
            now, 1e-6, 450.0, 8.0, 120000.0, -5.0, 3.5, 500.0, false
        );
        
        SolarData data3 = new SolarData(
            now, 2e-6, 450.0, 8.0, 120000.0, -5.0, 3.5, 500.0, false
        );

        assertEquals(data1, data2, "Одинаковые данные должны быть равны");
        assertEquals(data1.hashCode(), data2.hashCode(), "HashCode должен быть одинаковым");
        assertNotEquals(data1, data3, "Разные данные не должны быть равны");
    }

    @Test
    @DisplayName("Тест: ToString")
    void testToString() {
        SolarData data = new SolarData(
            Instant.now(),
            1e-6, 450.0, 8.0, 120000.0, -5.0, 3.5, 500.0, false
        );

        String str = data.toString();
        
        assertNotNull(str);
        assertTrue(str.contains("SolarData"));
        assertTrue(str.contains("xrayFlux"));
        assertTrue(str.contains("solarWindSpeed"));
    }
}
