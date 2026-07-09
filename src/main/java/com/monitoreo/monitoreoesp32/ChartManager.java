/*
 * Gestiona la creación y actualización de las gráficas temporales.
 */
package com.monitoreo.monitoreoesp32;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.util.List;
import javax.swing.JPanel;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.DateAxis;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.plot.XYPlot;
import org.jfree.chart.renderer.xy.XYLineAndShapeRenderer;
import org.jfree.data.time.Second;
import org.jfree.data.time.TimeSeries;
import org.jfree.data.time.TimeSeriesCollection;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 *
 * @author X4VIER19
 */
public class ChartManager {

    private JFreeChart chart;
    private TimeSeriesCollection dataset;
    private TimeSeries tempSeries;
    private TimeSeries humAirSeries;
    private TimeSeries humSoilSeries;

    /**
     * Crea una gráfica de líneas temporal vacía
     */
    public ChartPanel crearGraficaTemporal() {
        // Crear series de tiempo
        tempSeries = new TimeSeries("Temperatura (°C)");
        humAirSeries = new TimeSeries("Humedad Aire (%)");
        humSoilSeries = new TimeSeries("Humedad Suelo (%)");

        // Crear dataset
        dataset = new TimeSeriesCollection();
        dataset.addSeries(tempSeries);
        dataset.addSeries(humAirSeries);
        dataset.addSeries(humSoilSeries);

        // Crear gráfica
        chart = ChartFactory.createTimeSeriesChart(
                "Monitoreo de Sensores en Tiempo Real", // Título
                "Fecha/Hora", // Eje X
                "Valores", // Eje Y
                dataset, // Datos
                true, // Mostrar leyenda
                true, // Tooltips
                false // URLs
        );

        // Personalizar apariencia
        personalizarGrafica();

        // Crear panel contenedor
        ChartPanel chartPanel = new ChartPanel(chart);
        chartPanel.setPreferredSize(new java.awt.Dimension(900, 400));
        chartPanel.setMouseWheelEnabled(true);
        chartPanel.setBackground(Color.WHITE);

        return chartPanel;
    }

    /**
     * Personaliza el estilo de la gráfica
     */
    private void personalizarGrafica() {
        // Fondo blanco
        chart.setBackgroundPaint(Color.WHITE);

        // Obtener el plot
        XYPlot plot = (XYPlot) chart.getPlot();
        plot.setBackgroundPaint(Color.WHITE);
        plot.setDomainGridlinePaint(new Color(224, 224, 224));
        plot.setRangeGridlinePaint(new Color(224, 224, 224));
        plot.setOutlinePaint(new Color(200, 200, 200));

        // Configurar renderer (colores y grosor de líneas)
        XYLineAndShapeRenderer renderer = new XYLineAndShapeRenderer();

        // Temperatura - Rojo/Naranja
        renderer.setSeriesPaint(0, new Color(231, 76, 60));
        renderer.setSeriesStroke(0, new BasicStroke(2.5f));
        renderer.setSeriesShapesVisible(0, false);

        // Humedad Aire - Azul
        renderer.setSeriesPaint(1, new Color(52, 152, 219));
        renderer.setSeriesStroke(1, new BasicStroke(2.5f));
        renderer.setSeriesShapesVisible(1, false);

        // Humedad Suelo - Verde
        renderer.setSeriesPaint(2, new Color(39, 174, 96));
        renderer.setSeriesStroke(2, new BasicStroke(2.5f));
        renderer.setSeriesShapesVisible(2, false);

        plot.setRenderer(renderer);

        // Configurar eje X (fechas)
        DateAxis dateAxis = (DateAxis) plot.getDomainAxis();
        dateAxis.setDateFormatOverride(new SimpleDateFormat("HH:mm:ss"));
        dateAxis.setLabelFont(new Font("Segoe UI", Font.PLAIN, 12));
        dateAxis.setTickLabelFont(new Font("Segoe UI", Font.PLAIN, 10));

        // Configurar eje Y (valores)
        NumberAxis valueAxis = (NumberAxis) plot.getRangeAxis();
        valueAxis.setLabelFont(new Font("Segoe UI", Font.PLAIN, 12));
        valueAxis.setTickLabelFont(new Font("Segoe UI", Font.PLAIN, 10));

        // Configurar título
        chart.getTitle().setFont(new Font("Segoe UI", Font.BOLD, 16));
        chart.getTitle().setPaint(new Color(44, 62, 80));

        // Configurar leyenda
        chart.getLegend().setItemFont(new Font("Segoe UI", Font.PLAIN, 12));
        chart.getLegend().setBackgroundPaint(Color.WHITE);
    }

    /**
     * Actualiza la gráfica con nuevas lecturas
     */
    public void actualizarGrafica(List<SensorData> lecturas, boolean mostrarTemp, boolean mostrarHumAir, boolean mostrarHumSoil) {
        // Limpiar series
        tempSeries.clear();
        humAirSeries.clear();
        humSoilSeries.clear();

        // Agregar datos
        for (SensorData lectura : lecturas) {
            Date fecha = new Date(lectura.getTimestamp() * 1000L); // Convertir Unix timestamp a Date
            Second segundo = new Second(fecha);

            if (mostrarTemp) {
                tempSeries.add(segundo, lectura.getTemperatura());
            }
            if (mostrarHumAir) {
                humAirSeries.add(segundo, lectura.getHumedadAire());
            }
            if (mostrarHumSoil) {
                humSoilSeries.add(segundo, lectura.getHumedadSuelo());
            }
        }

        // Actualizar dataset
        dataset.removeAllSeries();
        if (mostrarTemp) {
            dataset.addSeries(tempSeries);
        }
        if (mostrarHumAir) {
            dataset.addSeries(humAirSeries);
        }
        if (mostrarHumSoil) {
            dataset.addSeries(humSoilSeries);
        }
    }

    /**
     * Filtra lecturas por rango temporal
     */
    public List<SensorData> filtrarPorRango(List<SensorData> todasLasLecturas, String rango) {
        if (todasLasLecturas.isEmpty()) {
            return todasLasLecturas;
        }

        rango = rango.trim();

        long tiempoActual = System.currentTimeMillis() / 1000;
        long tiempoInicio;

        switch (rango) {
            case "Última hora":
                tiempoInicio = tiempoActual - 3600;
                break;
            case "6 horas":
                tiempoInicio = tiempoActual - (6 * 3600);
                break;
            case "24 horas":
                tiempoInicio = tiempoActual - (24 * 3600);
                break;
            case "7 días":
                tiempoInicio = tiempoActual - (7 * 24 * 3600);
                break;
            case "30 días":
                tiempoInicio = tiempoActual - (30 * 24 * 3600);
                break;
            default:
                return todasLasLecturas;
        }

        // Filtrar lecturas
        List<SensorData> lecturasFiltradas = new java.util.ArrayList<>();
        for (SensorData lectura : todasLasLecturas) {
            if (lectura.getTimestamp() >= tiempoInicio) {
                lecturasFiltradas.add(lectura);
            }
        }

        return lecturasFiltradas;
    }
}
