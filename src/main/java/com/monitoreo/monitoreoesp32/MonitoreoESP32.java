/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */
package com.monitoreo.monitoreoesp32;

import com.formdev.flatlaf.FlatLightLaf;
import com.formdev.flatlaf.themes.FlatMacLightLaf;
import java.awt.Dimension;
import java.awt.Toolkit;
import javax.swing.JFrame;

/**
 *
 * @author X4VIER19
 */
public class MonitoreoESP32 {

    public static void main(String[] args) {
        FlatMacLightLaf.setup();

        MainFrame MAIN = new MainFrame();

        MAIN.setExtendedState(JFrame.MAXIMIZED_BOTH); // Se abre maximizada
        MAIN.setVisible(true);
    }
}
