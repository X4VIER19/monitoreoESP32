/*
 * Servicio de comunicación con Firebase Realtime Database.
 */
package com.monitoreo.monitoreoesp32;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 *
 * @author X4VIER19
 */
public class FirebaseService {
    private static final Logger logger = Logger.getLogger(FirebaseService.class.getName());

    private static final String BASE_URL = cargarBaseUrl();

    private static String cargarBaseUrl() {
        String url = System.getenv("FIREBASE_DB_URL");
        if (url != null && !url.isBlank()) {
            return normalizarUrl(url);
        }

        url = System.getProperty("firebase.db.url");
        if (url != null && !url.isBlank()) {
            return normalizarUrl(url);
        }

        Properties props = new Properties();
        try (InputStream in = FirebaseService.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (in != null) {
                props.load(in);
                url = props.getProperty("firebase.db.url");
                if (url != null && !url.isBlank()) {
                    return normalizarUrl(url);
                }
            }
        } catch (IOException e) {
            logger.log(Level.WARNING, "No se pudo leer config.properties", e);
        }

        logger.severe("No se configuró la URL de Firebase. Define la variable de entorno "
                + "FIREBASE_DB_URL, la propiedad -Dfirebase.db.url=... o crea "
                + "src/main/resources/config.properties (copia config.properties.example).");
        return null;
    }

    private static String normalizarUrl(String url) {
        return url.endsWith("/") ? url : url + "/";
    }
    
    public List<ESP32Device> obtenerDispositivos() {
        List<ESP32Device> dispositivos = new ArrayList<>();

        if (BASE_URL == null) {
            logger.severe("FirebaseService no está configurado: falta la URL de la base de datos.");
            return dispositivos;
        }

        try {
            String jsonResponse = hacerPeticionGET(BASE_URL + "sensores.json");
            
            if (jsonResponse == null || jsonResponse.equals("null")) {
                logger.warning("No hay dispositivos en la base de datos");
                return dispositivos;
            }
            
            JsonObject sensoresObj = JsonParser.parseString(jsonResponse).getAsJsonObject();
            
            for (Map.Entry<String, JsonElement> entry : sensoresObj.entrySet()) {
                String macAddress = entry.getKey();
                
                String nombreDispositivo = "ESP32-" + macAddress.substring(Math.max(0, macAddress.length() - 8));
                ESP32Device device = new ESP32Device(macAddress, nombreDispositivo);
                
                List<SensorData> lecturas = obtenerLecturasDispositivo(macAddress);
                device.setLecturas(lecturas);
                
                if (!lecturas.isEmpty()) {
                    SensorData ultimaLectura = lecturas.get(lecturas.size() - 1);
                    long tiempoActual = System.currentTimeMillis() / 1000;
                    long diferencia = tiempoActual - ultimaLectura.getTimestamp();
                    device.setOnline(diferencia < 300); // 300 segundos = 5 minutos
                }
                
                dispositivos.add(device);
                logger.info("Dispositivo cargado: " + macAddress + " con " + lecturas.size() + " lecturas");
            }
            
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error al obtener dispositivos", e);
        }
        
        return dispositivos;
    }
    
    /**
     * Obtiene todas las lecturas de un dispositivo específico
     */
    public List<SensorData> obtenerLecturasDispositivo(String macAddress) {
        List<SensorData> lecturas = new ArrayList<>();

        if (BASE_URL == null) {
            logger.severe("FirebaseService no está configurado: falta la URL de la base de datos.");
            return lecturas;
        }

        try {
            String url = BASE_URL + "sensores/" + macAddress + ".json";
            String jsonResponse = hacerPeticionGET(url);
            
            if (jsonResponse == null || jsonResponse.equals("null")) {
                logger.warning("No hay lecturas para el dispositivo: " + macAddress);
                return lecturas;
            }
            
            JsonObject lecturasObj = JsonParser.parseString(jsonResponse).getAsJsonObject();
            
            // Iterar sobre cada lectura
            for (Map.Entry<String, JsonElement> entry : lecturasObj.entrySet()) {
                String lecturaId = entry.getKey();
                JsonObject lecturaData = entry.getValue().getAsJsonObject();
                
                SensorData data = new SensorData();
                data.setId(lecturaId);
                data.setTemperatura(lecturaData.get("temperatura").getAsDouble());
                data.setHumedadAire(lecturaData.get("humedad_aire").getAsInt());
                data.setHumedadSuelo(lecturaData.get("humedad_suelo").getAsInt());
                data.setTimestamp(lecturaData.get("timestamp").getAsLong());
                
                lecturas.add(data);
            }
            
            // Ordenar por timestamp (más antiguo primero)
            lecturas.sort((a, b) -> Long.compare(a.getTimestamp(), b.getTimestamp()));
            
            logger.info("Cargadas " + lecturas.size() + " lecturas para " + macAddress);
            
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error al obtener lecturas del dispositivo: " + macAddress, e);
        }
        
        return lecturas;
    }
    
    /**
     * Obtiene las últimas N lecturas de un dispositivo
     */
    public List<SensorData> obtenerUltimasLecturas(String macAddress, int cantidad) {
        List<SensorData> todasLasLecturas = obtenerLecturasDispositivo(macAddress);

        if (cantidad <= 0) {
            return new ArrayList<>();
        }

        if (todasLasLecturas.size() <= cantidad) {
            return todasLasLecturas;
        }
        
        // Retornar las últimas N lecturas
        int inicio = todasLasLecturas.size() - cantidad;
        return todasLasLecturas.subList(inicio, todasLasLecturas.size());
    }
    
    /**
     * Realiza una petición GET a Firebase
     */
    private String hacerPeticionGET(String urlString) {
        HttpURLConnection connection = null;
        BufferedReader reader = null;
        
        try {
            URL url = new URL(urlString);
            connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(10000); // 10 segundos timeout
            connection.setReadTimeout(10000);
            
            int responseCode = connection.getResponseCode();
            
            if (responseCode == HttpURLConnection.HTTP_OK) {
                reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                StringBuilder response = new StringBuilder();
                String line;
                
                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }
                
                return response.toString();
            } else {
                logger.warning("Error en petición GET: código HTTP " + responseCode);
                return null;
            }
            
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error en petición HTTP GET a: " + urlString, e);
            return null;
        } finally {
            try {
                if (reader != null) reader.close();
                if (connection != null) connection.disconnect();
            } catch (Exception e) {
                logger.log(Level.WARNING, "Error cerrando conexión HTTP", e);
            }
        }
    }
}
