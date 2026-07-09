/*
 * Representa una lectura individual de sensores (temperatura, humedad).
 */
package com.monitoreo.monitoreoesp32;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;


/**
 *
 * @author X4VIER19
 */
public class SensorData {
    private String id;
    private double temperatura;
    private int humedadAire;
    private int humedadSuelo;
    private long timestamp;
    
    // Constructor vacío
    public SensorData() {
    }
    
    // Constructor con parámetros
    public SensorData(String id, double temperatura, int humedadAire, int humedadSuelo, long timestamp) {
        this.id = id;
        this.temperatura = temperatura;
        this.humedadAire = humedadAire;
        this.humedadSuelo = humedadSuelo;
        this.timestamp = timestamp;
    }

    public String getId() {
        return id;
    }

    public double getTemperatura() {
        return temperatura;
    }

    public int getHumedadAire() {
        return humedadAire;
    }

    public int getHumedadSuelo() {
        return humedadSuelo;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setId(String id) {
        this.id = id;
    }

    public void setTemperatura(double temperatura) {
        this.temperatura = temperatura;
    }

    public void setHumedadAire(int humedadAire) {
        this.humedadAire = humedadAire;
    }

    public void setHumedadSuelo(int humedadSuelo) {
        this.humedadSuelo = humedadSuelo;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }
    
    public String getFormattedDateTime() {
        Instant instant = Instant.ofEpochSecond(timestamp);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")
                .withZone(ZoneId.systemDefault());
        return formatter.format(instant);
    }

    @Override
    public String toString() {
        return "SensorData{" +
                "id='" + id + '\'' +
                ", temperatura=" + temperatura +
                ", humedadAire=" + humedadAire +
                ", humedadSuelo=" + humedadSuelo +
                ", timestamp=" + timestamp +
                '}';
    }
}