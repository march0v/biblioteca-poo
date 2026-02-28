/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.mainbiblioteca;
import javax.swing.SwingUtilities;

/**
 * Punto de entrada del sistema.
 * Inicia la aplicacion en el hilo de eventos de Swing.
 */
public class MainBiblioteca {

    public static void main(String[] args) {
        // Abre primero la pantalla de login.
        SwingUtilities.invokeLater(() ->
                new LoginGUI().setVisible(true));
    }
}
    
