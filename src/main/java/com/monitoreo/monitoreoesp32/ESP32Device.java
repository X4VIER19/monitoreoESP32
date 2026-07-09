/*
 * Representa un dispositivo ESP32 y sus lecturas de sensores.
 */
package com.monitoreo.monitoreoesp32;

import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author X4VIER19
 */
public class ESP32Device {

    private String macAddress;
    private String nombre;
    private String ubicacion;
    private boolean online;
    private List<SensorData> lecturas;

    // Constructor vacío
    public ESP32Device() {
        this.lecturas = new ArrayList<>();
    }

    // Constructor con parámetros
    public ESP32Device(String macAddress, String nombre) {
        this.macAddress = macAddress;
        this.nombre = nombre;
        this.lecturas = new ArrayList<>();
        this.online = false;
    }

    public void actualizarEstadoOnline() {
        if (lecturas.isEmpty()) {
            this.online = false;
            return;
        }

        SensorData ultimaLectura = lecturas.get(lecturas.size() - 1);
        long tiempoActual = System.currentTimeMillis() / 1000;
        long diferencia = tiempoActual - ultimaLectura.getTimestamp();
        this.online = diferencia < 300; // 300 segundos = 5 minutos
    }

    // Getters y Setters
    public String getMacAddress() {
        return macAddress;
    }

    public void setMacAddress(String macAddress) {
        this.macAddress = macAddress;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getUbicacion() {
        return ubicacion;
    }

    public void setUbicacion(String ubicacion) {
        this.ubicacion = ubicacion;
    }

    public boolean isOnline() {
        return online;
    }

    public void setOnline(boolean online) {
        this.online = online;
    }

    public List<SensorData> getLecturas() {
        return lecturas;
    }

    public void setLecturas(List<SensorData> lecturas) {
        this.lecturas = lecturas;
    }

    // Método para obtener la última lectura
    public SensorData getUltimaLectura() {
        if (lecturas.isEmpty()) {
            return null;
        }
        return lecturas.get(lecturas.size() - 1);
    }

    @Override
    public String toString() {
        return nombre + " (" + macAddress + ")";
    }
}
