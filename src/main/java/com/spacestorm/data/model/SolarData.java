package com.spacestorm.data.model;

import java.time.Instant;
import java.util.Objects;

/**
 * Модель данных о солнечной активности, полученных от спутников NASA и NOAA.
 * 
 * Этот класс агрегирует все необходимые параметры солнечной активности для
 * выполнения предсказания вероятности солнечной бури. Данные включают:
 * - Рентгеновское излучение от GOES спутников
 * - Параметры солнечного ветра от DSCOVR и ACE
 * - Геомагнитные индексы (Kp-index)
 * - Информацию о корональных выбросах массы (CME)
 * 
 * Все измерения имеют временную метку для синхронизации данных от разных источников.
 * 
 * @author Vladimir Kozulin
 * @version 1.0.0
 * 
 */
public class SolarData {

    /**
     * Временная метка измерения (UTC).
     * Используется для синхронизации данных от разных спутников.
     */
    private final Instant timestamp;

    /**
     * Интенсивность рентгеновского излучения Солнца в диапазоне 0.1-0.8 нм (Вт/м²).
     * Измеряется спутниками GOES. Значения выше 10⁻⁴ указывают на солнечную вспышку.
     * Классификация вспышек:
     * - A: < 10⁻⁷ Вт/м²
     * - B: 10⁻⁷ - 10⁻⁶ Вт/м²
     * - C: 10⁻⁶ - 10⁻⁵ Вт/м²
     * - M: 10⁻⁵ - 10⁻⁴ Вт/м² (средние вспышки)
     * - X: > 10⁻⁴ Вт/м² (сильные вспышки)
     */
    private final double xrayFlux;

    /**
     * Скорость солнечного ветра (км/с).
     * Измеряется спутниками DSCOVR и ACE на расстоянии ~1.5 млн км от Земли.
     * Нормальные значения: 300-500 км/с
     * Высокоскоростные потоки: 500-800 км/с
     * Экстремальные значения: > 800 км/с (указывают на возможную бурю)
     */
    private final double solarWindSpeed;

    /**
     * Плотность солнечного ветра (частиц/см³).
     * Нормальные значения: 5-10 частиц/см³
     * Повышенная плотность (> 20 частиц/см³) может указывать на приближение CME.
     */
    private final double solarWindDensity;

    /**
     * Температура солнечного ветра (Кельвины).
     * Нормальные значения: 10⁴ - 10⁵ K
     * Аномально высокие температуры могут указывать на активные процессы на Солнце.
     */
    private final double solarWindTemperature;

    /**
     * Компонента Bz межпланетного магнитного поля (нТл).
     * Это критически важный параметр для предсказания геомагнитных бурь.
     * Отрицательные значения Bz (южное направление) способствуют магнитному
     * пересоединению с магнитосферой Земли и вызывают геомагнитные бури.
     * Значения < -10 нТл указывают на высокую вероятность бури.
     */
    private final double magneticFieldBz;

    /**
     * Планетарный K-индекс (Kp-index) - мера глобальной геомагнитной активности.
     * Шкала от 0 до 9:
     * - 0-2: спокойные условия
     * - 3-4: слабая геомагнитная активность
     * - 5-6: умеренная геомагнитная буря
     * - 7-8: сильная геомагнитная буря
     * - 9: экстремальная геомагнитная буря
     */
    private final double kpIndex;

    /**
     * Скорость корональных выбросов массы (км/с).
     * CME со скоростью > 1000 км/с считаются быстрыми и опасными.
     * Значение 0 означает отсутствие зарегистрированных CME.
     */
    private final double cmeSpeed;

    /**
     * Флаг наличия активного корональ��ого выброса массы, направленного к Земле.
     * true - обнаружен CME, направленный к Земле (halo CME)
     * false - нет направленных к Земле CME
     */
    private final boolean hasCmeTowardsEarth;

    /**
     * Конструктор для создания полного набора данных о солнечной активности.
     * 
     * @param timestamp временная метка измерения (UTC)
     * @param xrayFlux интенсивность рентгеновского излучения (Вт/м²)
     * @param solarWindSpeed скорость солнечного ветра (км/с)
     * @param solarWindDensity плотность солнечного ветра (частиц/см³)
     * @param solarWindTemperature температура солнечного ветра (K)
     * @param magneticFieldBz компонента Bz магнитного поля (нТл)
     * @param kpIndex планетарный K-индекс (0-9)
     * @param cmeSpeed скорость CME (км/с)
     * @param hasCmeTowardsEarth флаг наличия CME, направленного к Земле
     */
    public SolarData(Instant timestamp, double xrayFlux, double solarWindSpeed,
                     double solarWindDensity, double solarWindTemperature,
                     double magneticFieldBz, double kpIndex, double cmeSpeed,
                     boolean hasCmeTowardsEarth) {
        this.timestamp = timestamp;
        this.xrayFlux = xrayFlux;
        this.solarWindSpeed = solarWindSpeed;
        this.solarWindDensity = solarWindDensity;
        this.solarWindTemperature = solarWindTemperature;
        this.magneticFieldBz = magneticFieldBz;
        this.kpIndex = kpIndex;
        this.cmeSpeed = cmeSpeed;
        this.hasCmeTowardsEarth = hasCmeTowardsEarth;
    }

    // Геттеры для всех полей

    public Instant getTimestamp() {
        return timestamp;
    }

    public double getXrayFlux() {
        return xrayFlux;
    }

    public double getSolarWindSpeed() {
        return solarWindSpeed;
    }

    public double getSolarWindDensity() {
        return solarWindDensity;
    }

    public double getSolarWindTemperature() {
        return solarWindTemperature;
    }

    public double getMagneticFieldBz() {
        return magneticFieldBz;
    }

    public double getKpIndex() {
        return kpIndex;
    }

    public double getCmeSpeed() {
        return cmeSpeed;
    }

    public boolean isHasCmeTowardsEarth() {
        return hasCmeTowardsEarth;
    }

    /**
     * Проверяет валидность данных.
     * Данные считаются валидными, если все параметры находятся в физически возможных диапазонах.
     * 
     * @return true если данные валидны, false в противном случае
     */
    public boolean isValid() {
        return xrayFlux >= 0 &&
               solarWindSpeed >= 0 && solarWindSpeed <= 3000 &&
               solarWindDensity >= 0 && solarWindDensity <= 1000 &&
               solarWindTemperature >= 0 &&
               kpIndex >= 0 && kpIndex <= 9 &&
               cmeSpeed >= 0 && cmeSpeed <= 5000;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        SolarData that = (SolarData) o;
        return Double.compare(xrayFlux, that.xrayFlux) == 0 &&
               Double.compare(solarWindSpeed, that.solarWindSpeed) == 0 &&
               Double.compare(solarWindDensity, that.solarWindDensity) == 0 &&
               Double.compare(solarWindTemperature, that.solarWindTemperature) == 0 &&
               Double.compare(magneticFieldBz, that.magneticFieldBz) == 0 &&
               Double.compare(kpIndex, that.kpIndex) == 0 &&
               Double.compare(cmeSpeed, that.cmeSpeed) == 0 &&
               hasCmeTowardsEarth == that.hasCmeTowardsEarth &&
               Objects.equals(timestamp, that.timestamp);
    }

    @Override
    public int hashCode() {
        return Objects.hash(timestamp, xrayFlux, solarWindSpeed, solarWindDensity,
                          solarWindTemperature, magneticFieldBz, kpIndex, cmeSpeed,
                          hasCmeTowardsEarth);
    }

    @Override
    public String toString() {
        return "SolarData{" +
               "timestamp=" + timestamp +
               ", xrayFlux=" + xrayFlux +
               ", solarWindSpeed=" + solarWindSpeed +
               ", solarWindDensity=" + solarWindDensity +
               ", solarWindTemperature=" + solarWindTemperature +
               ", magneticFieldBz=" + magneticFieldBz +
               ", kpIndex=" + kpIndex +
               ", cmeSpeed=" + cmeSpeed +
               ", hasCmeTowardsEarth=" + hasCmeTowardsEarth +
               '}';
    }
}
