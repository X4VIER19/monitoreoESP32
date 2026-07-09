# Monitoreo ESP32

Aplicación de escritorio (Java Swing) para visualizar en tiempo real las
lecturas de temperatura, humedad de aire y humedad de suelo enviadas por
dispositivos ESP32 a **Firebase Realtime Database**.

## Características

- Listado lateral de dispositivos ESP32 registrados, con indicador online/offline.
- Tarjetas de métricas (temperatura, humedad de aire, humedad de suelo) del dispositivo seleccionado.
- Gráfica temporal (JFreeChart) con filtro por rango (última hora, 6h, 24h, 7 días, 30 días) y selección de métricas visibles.
- Tabla de histórico con búsqueda, paginación y exportación a CSV.
- Actualización automática cada 10 segundos del dispositivo seleccionado.

## Tecnologías

- Java + Swing (NetBeans GUI Builder / Matisse)
- [JFreeChart](https://www.jfree.org/jfreechart/) para las gráficas
- [Gson](https://github.com/google/gson) para parseo de JSON
- [FlatLaf](https://www.formdev.com/flatlaf/) como Look and Feel
- Firebase Realtime Database (REST API, vía `HttpURLConnection`)
- Maven

Consulta `pom.xml` para las versiones exactas de cada dependencia.

## Requisitos

- JDK 11 o superior
- Maven 3.6+
- Un proyecto de Firebase con Realtime Database habilitado

## Configuración

La URL de tu base de datos de Firebase **no** debe quedar escrita en el código
fuente. La aplicación la busca, en este orden:

1. Variable de entorno `FIREBASE_DB_URL`
2. Propiedad de sistema `-Dfirebase.db.url=...`
3. Archivo `src/main/resources/config.properties` (no versionado en git)

Para la opción 3:

```bash
cp src/main/resources/config.properties.example src/main/resources/config.properties
```

y edita el archivo con la URL real de tu base de datos:

```properties
firebase.db.url=https://tu-proyecto-default-rtdb.firebaseio.com/
```

> ⚠️ Asegúrate de que las **reglas de seguridad** de tu Realtime Database no
> permitan lectura/escritura pública si vas a publicar este repositorio.

### Estructura esperada en Firebase

```
/sensores
  /<MAC_ADDRESS>
    /<id_lectura>
      temperatura: 24.5
      humedad_aire: 60
      humedad_suelo: 45
      timestamp: 1710000000
```

## Instalación y ejecución

```bash
mvn clean package
java -jar target/MonitoreoESP32-<version>.jar
```

O directamente desde NetBeans, abriendo el proyecto como proyecto Maven.

## Estructura del proyecto

```
src/main/java/com/monitoreo/monitoreoesp32/
├── MonitoreoESP32.java   # Punto de entrada
├── MainFrame.java/.form  # Ventana principal (UI)
├── ChartManager.java     # Lógica de la gráfica temporal
├── ESP32Device.java      # Modelo de dispositivo
├── SensorData.java       # Modelo de lectura de sensores
└── FirebaseService.java  # Cliente HTTP para Firebase Realtime Database
```

## Pendientes conocidos

- El botón "Agregar Nodo" está deshabilitado funcionalmente: el registro de
  nuevos dispositivos se hace actualmente desde el firmware del ESP32, no
  desde esta app.
- No hay tests automatizados.

## Licencia

Distribuido bajo licencia MIT. Ver [LICENSE](LICENSE).
