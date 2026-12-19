package com.dela.inventario.vista;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

/** Utilidades Swing compartidas (mensajes, tablas, ventanas). */
public final class VistaUtil {

    private VistaUtil() {
    }

    public static void configurarVentana(JFrame frame, String titulo, int ancho, int alto) {
        frame.setTitle(titulo);
        frame.setSize(ancho, alto);
        frame.setLocationRelativeTo(null); // centra en pantalla
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
    }

    public static JLabel etiqueta(String texto) {
        return new JLabel(texto);
    }

    public static JButton boton(String texto) {
        JButton btn = new JButton(texto);
        btn.setFocusPainted(false);
        return btn;
    }

    public static void mostrarError(Component parent, String mensaje) {
        JOptionPane.showMessageDialog(parent, mensaje, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void mostrarInfo(Component parent, String mensaje) {
        JOptionPane.showMessageDialog(parent, mensaje, "Información", JOptionPane.INFORMATION_MESSAGE);
    }

    /** Tabla de solo lectura (no se edita haciendo doble clic). */
    public static DefaultTableModel modeloTabla(String[] columnas) {
        return new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    /** Reemplaza todas las filas del modelo de tabla. */
    public static void cargarFilas(DefaultTableModel modelo, java.util.List<String[]> filas) {
        modelo.setRowCount(0);
        for (String[] fila : filas) {
            modelo.addRow(fila);
        }
    }
}
