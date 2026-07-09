# Monitoreo ESP32 - Sistema de Monitoreo de Sensores en Tiempo Real
![Java](https://img.shields.io/badge/Java-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Maven](https://img.shields.io/badge/Apache_Maven-C71A36?style=for-the-badge&logo=apache-maven&logoColor=white)
![Firebase](https://img.shields.io/badge/Firebase-FFCA28?style=for-the-badge&logo=firebase&logoColor=black)
![Swing](https://img.shields.io/badge/Java_Swing-437291?style=for-the-badge&logo=java&logoColor=white)
![JFreeChart](https://img.shields.io/badge/JFreeChart-2E8B57?style=for-the-badge)

Es una aplicación de escritorio desarrollada en Java orientada al **monitoreo remoto de sensores IoT**. El software se conecta en tiempo real a **Firebase Realtime Database** para visualizar las lecturas de temperatura, humedad de aire y humedad de suelo enviadas por dispositivos **ESP32**, combinando tarjetas de métricas, gráficas temporales interactivas (**JFreeChart**) y una tabla de histórico con búsqueda, paginación y exportación a CSV.

---

## 🚀 Características Principales

- **📡 Monitoreo en Tiempo Real:** Actualización automática cada 10 segundos del dispositivo seleccionado, con indicador visual online/offline.
- **📊 Gráficas Temporales Interactivas:** Visualización de temperatura y humedad a lo largo del tiempo, con filtro por rango (última hora, 6h, 24h, 7 días, 30 días) y selección de métricas visibles (`ChartManager.java`).
- **🗂️ Tabla de Histórico:** Búsqueda en tiempo real, paginación configurable y exportación de lecturas a **CSV**.
- **🔌 Múltiples Dispositivos:** Panel lateral con la lista de todos los ESP32 registrados en Firebase, cada uno con su propio historial de lecturas (`ESP32Device.java`).
- **🔒 Configuración Segura:** La URL de la base de datos se carga desde variables de entorno o un archivo de configuración externo, nunca hardcodeada en el código fuente.

---

## 🛠️ Requisitos del Sistema

- **Java JDK 11** o superior.
- **Gestor de dependencias:** Apache Maven.
- Un proyecto de **Firebase** con Realtime Database habilitado.
- Dispositivo(s) **ESP32** enviando lecturas al esquema esperado (ver sección de configuración).

---

## 🔧 Instalación y Ejecución

1. **Clonar el repositorio:**
   ```bash
   git clone https://github.com/X4VIER19/MonitoreoESP32.git
   cd MonitoreoESP32
   ```

2. **Configurar la conexión a Firebase** (elige una opción):

   **Opción A — archivo de configuración:**
   ```bash
   cp src/main/resources/config.properties.example src/main/resources/config.properties
   ```
   Edita `config.properties` con tu URL real:
   ```properties
   firebase.db.url=https://tu-proyecto-default-rtdb.firebaseio.com/
   ```

   **Opción B — variable de entorno:**
   ```bash
   export FIREBASE_DB_URL=https://tu-proyecto-default-rtdb.firebaseio.com/
   ```

   > ⚠️ Verifica que las **reglas de seguridad** de tu Realtime Database no permitan lectura/escritura pública antes de desplegar en producción.

3. **Compilar y ejecutar:**
   ```bash
   mvn clean package
   java -jar target/MonitoreoESP32-<version>.jar
   ```

   O ábrelo directamente en NetBeans como proyecto Maven.

---

## 🌐 Estructura Esperada en Firebase

```json
{
  "sensores": {
    "<MAC_ADDRESS>": {
      "<id_lectura>": {
        "temperatura": 24.5,
        "humedad_aire": 60,
        "humedad_suelo": 45,
        "timestamp": 1710000000
      }
    }
  }
}
```

---

## 📁 Estructura del Proyecto

```text
MonitoreoESP32/
│
├── src/main/java/com/monitoreo/monitoreoesp32/  # Código fuente principal
│   ├── MonitoreoESP32.java      # Punto de entrada (Main)
│   ├── MainFrame.java / .form   # Ventana principal (UI Swing)
│   ├── ChartManager.java        # Lógica de la gráfica temporal (JFreeChart)
│   ├── ESP32Device.java         # Modelo de dispositivo ESP32
│   ├── SensorData.java          # Modelo de lectura de sensores
│   └── FirebaseService.java     # Cliente HTTP para Firebase Realtime Database
│
├── src/main/resources/
│
├── .gitignore                   # Excluye target/, config.properties, etc.
├── .gitattributes               # Normaliza finales de línea entre SO
├── pom.xml                      # Configuración y dependencias de Maven
└── LICENSE                      # Licencia MIT
```

---

## 🧭 Pendientes Conocidos

- El botón **"Agregar Nodo"** aún no está implementado: el registro de nuevos dispositivos se hace desde el firmware del ESP32, no desde esta app.
- No hay tests automatizados todavía.

---
