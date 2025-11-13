/**
 * UI модуль для отображения данных
 */

const UI = {
    /**
     * Отобразить прогноз
     */
    displayPrediction(prediction, solarData) {
        const content = document.getElementById('content');
        const stormLevelClass = 'level-' + prediction.stormLevel.toLowerCase();
        const stormLevelName = this.getStormLevelName(prediction.stormLevel);
        
        const html = `
            <div class="dashboard">
                <!-- Карточка прогноза -->
                <div class="card">
                    <h2>📊 Прогноз солнечной бури</h2>
                    <div class="probability">${prediction.probability.toFixed(1)}%</div>
                    <div class="storm-level ${stormLevelClass}">
                        ${stormLevelName}
                    </div>
                    <div class="data-row">
                        <span class="data-label">Достоверность</span>
                        <span class="data-value">${(prediction.confidence * 100).toFixed(0)}%</span>
                    </div>
                    <div class="confidence-bar">
                        <div class="confidence-fill" style="width: ${(prediction.confidence * 100)}%"></div>
                    </div>
                    <div class="data-row">
                        <span class="data-label">Продолжительность</span>
                        <span class="data-value">${prediction.expectedDurationHours} ч</span>
                    </div>
                </div>

                <!-- Карточка описания -->
                <div class="card">
                    <h2>📝 Описание и рекомендации</h2>
                    <div class="description">
                        ${prediction.description}
                    </div>
                </div>

                <!-- Карточка временных рамок -->
                <div class="card">
                    <h2>⏰ Временные рамки</h2>
                    <div class="data-row">
                        <span class="data-label">Время прогноза</span>
                        <span class="data-value">${this.formatTime(prediction.predictionTime)}</span>
                    </div>
                    ${prediction.expectedStormTime ? `
                    <div class="data-row">
                        <span class="data-label">Ожидаемое начало</span>
                        <span class="data-value">${this.formatTime(prediction.expectedStormTime)}</span>
                    </div>
                    <div class="data-row">
                        <span class="data-label">Время до бури</span>
                        <span class="data-value">${this.getTimeUntil(prediction.expectedStormTime)}</span>
                    </div>
                    ` : '<p style="text-align: center; color: var(--text-muted); margin-top: 1em;">Буря не ожидается</p>'}
                </div>

                <!-- Карточка параметров солнечной активности -->
                ${solarData ? this.createSolarDataCard(solarData) : ''}
            </div>
        `;
        
        content.innerHTML = html;
        
        // Обновляем время последнего обновления
        document.getElementById('last-update-time').textContent = this.formatTime(new Date());
    },
    
    /**
     * Создать карточку с параметрами солнечной активности
     */
    createSolarDataCard(solarData) {
        return `
            <div class="card" style="grid-column: 1 / -1;">
                <h2>🛰️ Данные от спутников</h2>
                <div class="parameters-grid">
                    <div class="parameter-item">
                        <span class="parameter-label">Рентген. излучение</span>
                        <div>
                            <span class="parameter-value">${solarData.xrayFlux.toExponential(1)}</span>
                            <span class="parameter-unit">Вт/м²</span>
                        </div>
                        <span class="parameter-label">${this.getXrayClass(solarData.xrayFlux)}-класс</span>
                    </div>
                    
                    <div class="parameter-item">
                        <span class="parameter-label">Скорость ветра</span>
                        <div>
                            <span class="parameter-value">${solarData.solarWindSpeed.toFixed(0)}</span>
                            <span class="parameter-unit">км/с</span>
                        </div>
                    </div>
                    
                    <div class="parameter-item">
                        <span class="parameter-label">Плотность ветра</span>
                        <div>
                            <span class="parameter-value">${solarData.solarWindDensity.toFixed(1)}</span>
                            <span class="parameter-unit">p/см³</span>
                        </div>
                    </div>
                    
                    <div class="parameter-item">
                        <span class="parameter-label">Температура</span>
                        <div>
                            <span class="parameter-value">${(solarData.solarWindTemperature / 1000).toFixed(0)}</span>
                            <span class="parameter-unit">×10³ K</span>
                        </div>
                    </div>
                    
                    <div class="parameter-item ${solarData.magneticFieldBz < 0 ? 'danger' : ''}">
                        <span class="parameter-label">Магнитное поле Bz</span>
                        <div>
                            <span class="parameter-value">${solarData.magneticFieldBz.toFixed(1)}</span>
                            <span class="parameter-unit">нТл</span>
                        </div>
                        <span class="parameter-label">${solarData.magneticFieldBz >= 0 ? '⬆️ Север' : '⬇️ Юг'}</span>
                    </div>
                    
                    <div class="parameter-item">
                        <span class="parameter-label">Kp-индекс</span>
                        <div>
                            <span class="parameter-value">${solarData.kpIndex.toFixed(1)}</span>
                        </div>
                    </div>
                    
                    ${solarData.cmeSpeed > 0 ? `
                    <div class="parameter-item">
                        <span class="parameter-label">Скорость CME</span>
                        <div>
                            <span class="parameter-value">${solarData.cmeSpeed.toFixed(0)}</span>
                            <span class="parameter-unit">км/с</span>
                        </div>
                    </div>
                    ` : ''}
                </div>
            </div>
        `;
    },
    
    /**
     * Отобразить ошибку
     */
    displayError(error) {
        const content = document.getElementById('content');
        content.innerHTML = `
            <div class="error-container">
                <h2>❌ Ошибка загрузки данных</h2>
                <p>${error.message || 'Неизвестная ошибка'}</p>
                <p style="margin-top: 1em; color: var(--text-muted);">
                    Проверьте, что сервер запущен и доступен по адресу /api/prediction
                </p>
            </div>
        `;
    },
    
    /**
     * Отобразить загрузку
     */
    displayLoading() {
        const content = document.getElementById('content');
        content.innerHTML = `
            <div class="loading-container">
                <div class="spinner"></div>
                <p>Загрузка данных от спутников NASA и NOAA...</p>
            </div>
        `;
    },
    
    /**
     * Получить название уровня бури
     */
    getStormLevelName(level) {
        const names = {
            'NONE': '✅ Нет бури',
            'MINOR': '⚠️ Слабая буря',
            'MODERATE': '🟡 Умеренная буря',
            'STRONG': '🟠 Сильная буря',
            'SEVERE': '🔴 Серьезная буря',
            'EXTREME': '🚨 ЭКСТРЕМАЛЬНАЯ БУРЯ'
        };
        return names[level] || level;
    },
    
    /**
     * Получить класс рентгеновской вспышки
     */
    getXrayClass(flux) {
        if (flux >= 1e-4) return 'X';
        if (flux >= 1e-5) return 'M';
        if (flux >= 1e-6) return 'C';
        if (flux >= 1e-7) return 'B';
        return 'A';
    },
    
    /**
     * Форматировать время
     */
    formatTime(timestamp) {
        const date = new Date(timestamp);
        return date.toLocaleString('ru-RU', {
            year: 'numeric',
            month: '2-digit',
            day: '2-digit',
            hour: '2-digit',
            minute: '2-digit',
            second: '2-digit'
        });
    },
    
    /**
     * Получить время до события
     */
    getTimeUntil(timestamp) {
        const now = new Date();
        const target = new Date(timestamp);
        const diff = target - now;
        
        if (diff < 0) {
            return 'Уже началась';
        }
        
        const hours = Math.floor(diff / (1000 * 60 * 60));
        const minutes = Math.floor((diff % (1000 * 60 * 60)) / (1000 * 60));
        
        if (hours > 24) {
            const days = Math.floor(hours / 24);
            return `${days} дн ${hours % 24} ч`;
        }
        
        return `${hours} ч ${minutes} мин`;
    }
};
