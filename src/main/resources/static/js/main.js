/**
 * Главный файл приложения
 */

// Глобальные переменные
let currentPrediction = null;
let currentSolarData = null;
let updateInterval = null;

/**
 * Инициализация приложения
 */
document.addEventListener('DOMContentLoaded', function() {
    console.log('🌞 SpaceStormPredictor загружен');
    
    // Инициализируем 3D визуализацию
    initVisualization();
    
    // Загружаем первый прогноз
    loadPrediction();
    
    // Настраиваем автоматическое обновление каждые 30 секунд
    updateInterval = setInterval(loadPrediction, 30000);
    
    // Настраиваем кнопки управления визуализацией
    setupVisualizationControls();
    
    console.log('✅ Инициализация завершена');
});

/**
 * Инициализация 3D визуализации
 */
function initVisualization() {
    try {
        magnetosphereViz = new MagnetosphereVisualization('three-container');
        console.log('✅ 3D визуализация инициализирована');
    } catch (error) {
        console.error('❌ Ошибка инициализации 3D визуализации:', error);
    }
}

/**
 * Настройка кнопок управления визуализацией
 */
function setupVisualizationControls() {
    // Кнопка паузы/воспроизведения
    const toggleBtn = document.getElementById('toggle-rotation');
    if (toggleBtn) {
        toggleBtn.addEventListener('click', function() {
            if (magnetosphereViz) {
                const isRotating = magnetosphereViz.toggleRotation();
                this.textContent = isRotating ? '⏸️ Пауза' : '▶️ Старт';
            }
        });
    }
    
    // Кнопка сброса камеры
    const resetBtn = document.getElementById('reset-camera');
    if (resetBtn) {
        resetBtn.addEventListener('click', function() {
            if (magnetosphereViz) {
                magnetosphereViz.resetCamera();
            }
        });
    }
}

/**
 * Загрузка прогноза
 */
async function loadPrediction() {
    console.log('🔄 Загрузка прогноза...');
    
    // Показываем индикатор загрузки (только при первой загрузке)
    if (!currentPrediction) {
        UI.displayLoading();
    }
    
    try {
        // Параллельно загружаем прогноз и данные от спутников
        const [prediction, solarData] = await Promise.all([
            API.getPrediction(),
            API.getSolarData().catch(err => {
                console.warn('⚠️ Не удалось загрузить данные от спутников:', err);
                return null;
            })
        ]);
        
        // Сохраняем данные
        currentPrediction = prediction;
        currentSolarData = solarData;
        
        // Отображаем прогноз
        UI.displayPrediction(prediction, solarData);
        
        // Обновляем 3D визуализацию
        if (magnetosphereViz && solarData) {
            magnetosphereViz.updateVisualization(solarData);
        }
        
        // Показываем уведомление если буря критическая
        if (prediction.probability > 70 && 
            (prediction.stormLevel === 'SEVERE' || prediction.stormLevel === 'EXTREME')) {
            showCriticalAlert(prediction);
        }
        
        console.log('✅ Прогноз загружен:', prediction.probability.toFixed(1) + '%', prediction.stormLevel);
        
    } catch (error) {
        console.error('❌ Ошибка загрузки прогноза:', error);
        UI.displayError(error);
    }
}

/**
 * Показать критическое предупреждение
 */
function showCriticalAlert(prediction) {
    // Проверяем, поддерживает ли браузер уведомления
    if ('Notification' in window && Notification.permission === 'granted') {
        new Notification('🚨 Критическое предупреждение!', {
            body: `Вероятность солнечной бури: ${prediction.probability.toFixed(1)}%\nУровень: ${UI.getStormLevelName(prediction.stormLevel)}`,
            icon: '/favicon.ico',
            tag: 'storm-alert',
            requireInteraction: true
        });
    } else if ('Notification' in window && Notification.permission !== 'denied') {
        // Запрашиваем разрешение на уведомления
        Notification.requestPermission();
    }
    
    // Также показываем визуальное предупреждение
    console.warn('🚨 КРИТИЧЕСКОЕ ПРЕДУПРЕЖДЕНИЕ:', prediction.description);
}

/**
 * Получить текущий прогноз
 */
function getCurrentPrediction() {
    return currentPrediction;
}

/**
 * Получить текущие данные от спутников
 */
function getCurrentSolarData() {
    return currentSolarData;
}

/**
 * Остановить автоматическое обновление
 */
function stopAutoUpdate() {
    if (updateInterval) {
        clearInterval(updateInterval);
        updateInterval = null;
        console.log('⏸️ Автоматическое обновление остановлено');
    }
}

/**
 * Запустить автоматическое обновление
 */
function startAutoUpdate(intervalMs = 30000) {
    stopAutoUpdate();
    updateInterval = setInterval(loadPrediction, intervalMs);
    console.log('▶️ Автоматическое обновление запущено:', intervalMs + 'ms');
}

/**
 * Очистка при закрытии страницы
 */
window.addEventListener('beforeunload', function() {
    stopAutoUpdate();
    if (magnetosphereViz) {
        magnetosphereViz.dispose();
    }
});

// Экспортируем функции для использования в HTML
window.loadPrediction = loadPrediction;
window.getCurrentPrediction = getCurrentPrediction;
window.getCurrentSolarData = getCurrentSolarData;
window.stopAutoUpdate = stopAutoUpdate;
window.startAutoUpdate = startAutoUpdate;
