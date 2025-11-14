/**
 * 3D Визуализация магнитосферы Земли с использованием Three.js
 */

class MagnetosphereVisualization {
    constructor(containerId) {
        this.container = document.getElementById(containerId);
        this.scene = null;
        this.camera = null;
        this.renderer = null;
        this.controls = null;
        this.earth = null;
        this.magnetosphere = null;
        this.solarWind = [];
        this.isRotating = true;
        this.animationId = null;
        
        this.init();
    }
    
    /**
     * Инициализация сцены
     */
    init() {
        // Создаем сцену
        this.scene = new THREE.Scene();
        this.scene.background = new THREE.Color(0x0a0e27);
        
        // Создаем камеру
        const width = this.container.clientWidth;
        const height = this.container.clientHeight;
        this.camera = new THREE.PerspectiveCamera(45, width / height, 0.1, 1000);
        this.camera.position.set(0, 5, 15);
        this.camera.lookAt(0, 0, 0);
        
        // Создаем рендерер
        this.renderer = new THREE.WebGLRenderer({ antialias: true, alpha: true });
        this.renderer.setSize(width, height);
        this.renderer.setPixelRatio(window.devicePixelRatio);
        this.container.appendChild(this.renderer.domElement);
        
        // Добавляем контролы для вращения камеры
        this.controls = new THREE.OrbitControls(this.camera, this.renderer.domElement);
        this.controls.enableDamping = true;
        this.controls.dampingFactor = 0.05;
        this.controls.minDistance = 5;
        this.controls.maxDistance = 30;
        
        // Добавляем освещение
        this.addLights();
        
        // Создаем объекты
        this.createEarth();
        this.createMagnetosphere();
        this.createSolarWind();
        this.createStars();
        
        // Обработчик изменения размера окна
        window.addEventListener('resize', () => this.onWindowResize());
        
        // Запускаем анимацию
        this.animate();
    }
    
    /**
     * Добавление освещения
     */
    addLights() {
        // Ambient light
        const ambientLight = new THREE.AmbientLight(0x404040, 0.5);
        this.scene.add(ambientLight);
        
        // Directional light (Солнце)
        const sunLight = new THREE.DirectionalLight(0xffffff, 1);
        sunLight.position.set(10, 0, 0);
        this.scene.add(sunLight);
        
        // Point light для подсветки Земли
        const pointLight = new THREE.PointLight(0x4fc3f7, 0.5);
        pointLight.position.set(0, 0, 0);
        this.scene.add(pointLight);
    }
    
    /**
     * Создание Земли
     */
    createEarth() {
        const geometry = new THREE.SphereGeometry(1, 64, 64);
        
        // Материал с текстурой Земли (упрощенный)
        const material = new THREE.MeshPhongMaterial({
            color: 0x4fc3f7,
            emissive: 0x112244,
            shininess: 10,
            transparent: true,
            opacity: 0.9
        });
        
        this.earth = new THREE.Mesh(geometry, material);
        this.scene.add(this.earth);
        
        // Добавляем атмосферу
        const atmosphereGeometry = new THREE.SphereGeometry(1.1, 64, 64);
        const atmosphereMaterial = new THREE.MeshBasicMaterial({
            color: 0x4fc3f7,
            transparent: true,
            opacity: 0.1,
            side: THREE.BackSide
        });
        const atmosphere = new THREE.Mesh(atmosphereGeometry, atmosphereMaterial);
        this.earth.add(atmosphere);
    }
    
    /**
     * Создание магнитосферы
     */
    createMagnetosphere() {
        // Создаем форму магнитосферы (вытянутая сфера)
        const geometry = new THREE.SphereGeometry(2, 32, 32);
        
        // Деформируем геометрию для создания формы магнитосферы
        const positions = geometry.attributes.position;
        for (let i = 0; i < positions.count; i++) {
            const x = positions.getX(i);
            const y = positions.getY(i);
            const z = positions.getZ(i);
            
            // Сжимаем со стороны Солнца, растягиваем с противоположной
            const newX = x > 0 ? x * 0.7 : x * 1.5;
            positions.setX(i, newX);
        }
        
        const material = new THREE.MeshBasicMaterial({
            color: 0x7c4dff,
            transparent: true,
            opacity: 0.15,
            wireframe: true
        });
        
        this.magnetosphere = new THREE.Mesh(geometry, material);
        this.scene.add(this.magnetosphere);
        
        // Добавляем силовые линии магнитного поля
        this.createFieldLines();
    }
    
    /**
     * Создание силовых линий магнитного поля
     */
    createFieldLines() {
        const fieldLinesGroup = new THREE.Group();
        
        for (let i = 0; i < 12; i++) {
            const angle = (i / 12) * Math.PI * 2;
            const curve = new THREE.QuadraticBezierCurve3(
                new THREE.Vector3(0, 1.2 * Math.cos(angle), 1.2 * Math.sin(angle)),
                new THREE.Vector3(-2, 2 * Math.cos(angle), 2 * Math.sin(angle)),
                new THREE.Vector3(0, -1.2 * Math.cos(angle), -1.2 * Math.sin(angle))
            );
            
            const points = curve.getPoints(50);
            const geometry = new THREE.BufferGeometry().setFromPoints(points);
            const material = new THREE.LineBasicMaterial({
                color: 0x7c4dff,
                transparent: true,
                opacity: 0.3
            });
            
            const line = new THREE.Line(geometry, material);
            fieldLinesGroup.add(line);
        }
        
        this.scene.add(fieldLinesGroup);
    }
    
    /**
     * Создание частиц солнечного ветра
     */
    createSolarWind() {
        const particleCount = 200;
        
        for (let i = 0; i < particleCount; i++) {
            const geometry = new THREE.SphereGeometry(0.05, 8, 8);
            const material = new THREE.MeshBasicMaterial({
                color: 0xff9800,
                transparent: true,
                opacity: 0.6
            });
            
            const particle = new THREE.Mesh(geometry, material);
            
            // Случайная позиция справа (со стороны Солнца)
            particle.position.set(
                10 + Math.random() * 5,
                (Math.random() - 0.5) * 10,
                (Math.random() - 0.5) * 10
            );
            
            // Скорость движения
            particle.velocity = -0.1 - Math.random() * 0.05;
            
            this.solarWind.push(particle);
            this.scene.add(particle);
        }
    }
    
    /**
     * Создание звёздного фона
     */
    createStars() {
        const starsGeometry = new THREE.BufferGeometry();
        const starsMaterial = new THREE.PointsMaterial({
            color: 0xffffff,
            size: 0.1,
            transparent: true,
            opacity: 0.8
        });
        
        const starsVertices = [];
        for (let i = 0; i < 1000; i++) {
            const x = (Math.random() - 0.5) * 100;
            const y = (Math.random() - 0.5) * 100;
            const z = (Math.random() - 0.5) * 100;
            starsVertices.push(x, y, z);
        }
        
        starsGeometry.setAttribute('position', new THREE.Float32BufferAttribute(starsVertices, 3));
        const stars = new THREE.Points(starsGeometry, starsMaterial);
        this.scene.add(stars);
    }
    
    /**
     * Обновление визуализации на основе данных
     */
    updateVisualization(solarData) {
        if (!solarData) return;
        
        // Обновляем интенсивность солнечного ветра
        const windSpeed = solarData.solarWindSpeed || 400;
        const speedFactor = windSpeed / 400; // Нормализуем относительно средней скорости
        
        // Обновляем скорость частиц
        this.solarWind.forEach(particle => {
            particle.velocity = (-0.1 - Math.random() * 0.05) * speedFactor;
        });
        
        // Обновляем цвет магнитосферы в зависимости от Bz
        const bz = solarData.magneticFieldBz || 0;
        if (bz < -10) {
            // Сильное южное поле - опасно (красный)
            this.magnetosphere.material.color.setHex(0xff4444);
        } else if (bz < 0) {
            // Слабое южное поле - предупреждение (оранжевый)
            this.magnetosphere.material.color.setHex(0xff9800);
        } else {
            // Северное поле - безопасно (фиолетовый)
            this.magnetosphere.material.color.setHex(0x7c4dff);
        }
        
        // Обновляем размер магнитосферы в зависимости от давления солнечного ветра
        const density = solarData.solarWindDensity || 7;
        const pressure = windSpeed * density;
        const compressionFactor = Math.max(0.7, Math.min(1.0, 1.0 - (pressure - 3000) / 10000));
        this.magnetosphere.scale.x = compressionFactor;
    }
    
    /**
     * Анимация
     */
    animate() {
        this.animationId = requestAnimationFrame(() => this.animate());
        
        // Вращение Земли
        if (this.isRotating) {
            this.earth.rotation.y += 0.001;
        }
        
        // Анимация солнечного ветра
        this.solarWind.forEach(particle => {
            particle.position.x += particle.velocity;
            
            // Если частица ушла за Землю, возвращаем её обратно
            if (particle.position.x < -10) {
                particle.position.x = 15;
                particle.position.y = (Math.random() - 0.5) * 10;
                particle.position.z = (Math.random() - 0.5) * 10;
            }
            
            // Проверка столкновения с магнитосферой
            const distance = Math.sqrt(
                Math.pow(particle.position.x, 2) +
                Math.pow(particle.position.y, 2) +
                Math.pow(particle.position.z, 2)
            );
            
            if (distance < 2.5) {
                // Частица отклоняется магнитосферой
                particle.position.y += (Math.random() - 0.5) * 0.2;
                particle.position.z += (Math.random() - 0.5) * 0.2;
            }
        });
        
        // Обновляем контролы
        this.controls.update();
        
        // Рендерим сцену
        this.renderer.render(this.scene, this.camera);
    }
    
    /**
     * Переключение вращения
     */
    toggleRotation() {
        this.isRotating = !this.isRotating;
        return this.isRotating;
    }
    
    /**
     * Сброс камеры
     */
    resetCamera() {
        this.camera.position.set(0, 5, 15);
        this.camera.lookAt(0, 0, 0);
        this.controls.reset();
    }
    
    /**
     * Обработка изменения размера окна
     */
    onWindowResize() {
        const width = this.container.clientWidth;
        const height = this.container.clientHeight;
        
        this.camera.aspect = width / height;
        this.camera.updateProjectionMatrix();
        
        this.renderer.setSize(width, height);
    }
    
    /**
     * Очистка ресурсов
     */
    dispose() {
        if (this.animationId) {
            cancelAnimationFrame(this.animationId);
        }
        
        this.renderer.dispose();
        this.controls.dispose();
        
        // Очистка геометрий и материалов
        this.scene.traverse(object => {
            if (object.geometry) {
                object.geometry.dispose();
            }
            if (object.material) {
                if (Array.isArray(object.material)) {
                    object.material.forEach(material => material.dispose());
                } else {
                    object.material.dispose();
                }
            }
        });
    }
}

// Глобальная переменная для визуализации
let magnetosphereViz = null;
