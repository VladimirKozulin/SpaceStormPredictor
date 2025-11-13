/**
 * API модуль для работы с backend
 */

const API = {
    baseUrl: '/api',
    
    /**
     * Получить текущий прогноз солнечной бури
     */
    async getPrediction() {
        try {
            const response = await fetch(`${this.baseUrl}/prediction`);
            if (!response.ok) {
                throw new Error(`HTTP error! status: ${response.status}`);
            }
            return await response.json();
        } catch (error) {
            console.error('Ошибка при получении прогноза:', error);
            throw error;
        }
    },
    
    /**
     * Получить данные от спутников
     */
    async getSolarData() {
        try {
            const response = await fetch(`${this.baseUrl}/solar-data`);
            if (!response.ok) {
                throw new Error(`HTTP error! status: ${response.status}`);
            }
            return await response.json();
        } catch (error) {
            console.error('Ошибка при получении данных от спутников:', error);
            throw error;
        }
    },
    
    /**
     * Проверить состояние системы
     */
    async getHealth() {
        try {
            const response = await fetch(`${this.baseUrl}/health`);
            if (!response.ok) {
                throw new Error(`HTTP error! status: ${response.status}`);
            }
            return await response.json();
        } catch (error) {
            console.error('Ошибка при проверке здоровья системы:', error);
            throw error;
        }
    },
    
    /**
     * Получить информацию о системе
     */
    async getInfo() {
        try {
            const response = await fetch(`${this.baseUrl}/info`);
            if (!response.ok) {
                throw new Error(`HTTP error! status: ${response.status}`);
            }
            return await response.json();
        } catch (error) {
            console.error('Ошибка при получении информации:', error);
            throw error;
        }
    }
};
