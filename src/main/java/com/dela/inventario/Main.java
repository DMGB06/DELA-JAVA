package com.dela.inventario;

import com.dela.inventario.vista.DelaUi;
import com.dela.inventario.vista.LoginView;

import javax.swing.*;

/** Punto de entrada de la aplicación de escritorio. */
public class Main {

    public static void main(String[] args) {
        // Swing debe iniciarse en el hilo de la interfaz (EDT)
        SwingUtilities.invokeLater(() -> {
            DelaUi.aplicarTema();              // tema FlatLaf moderno
            new LoginView().setVisible(true);  // abre pantalla de login
        });
    }
}
