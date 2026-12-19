package com.dela.inventario.vista;

import com.dela.inventario.controlador.StockController;
import com.dela.inventario.servicio.InventarioObserver;
import com.dela.inventario.servicio.InventarioService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

/**
 * Pantalla consulta de stock (RF05).
 * Implementa Observer para actualizarse sola al cambiar el inventario.
 */
public class StockView extends JPanel implements InventarioObserver {

    private final InventarioService inventarioService;
    private final DefaultTableModel modelo;
    private final JTable tabla;
    private final JLabel lblTotal = new JLabel();
    private final JButton btnActualizar = DelaUi.botonSecundario("Actualizar");

    private StockController controller;
    private boolean observadorActivo;

    public StockView(InventarioService inventarioService) {
        this.inventarioService = inventarioService;
        setLayout(new BorderLayout());
        setBackground(DelaTheme.FONDO_APP);

        modelo = DelaUi.modeloTabla(new String[]{
                "Producto", "Unidad", "Stock actual", "Stock mínimo", "Descripción", "ID"
        });
        tabla = DelaUi.tablaEstilizada(modelo);
        ocultarColumnaId(tabla);

        lblTotal.setFont(DelaTheme.FONT_NORMAL.deriveFont(Font.BOLD));
        lblTotal.setForeground(DelaTheme.TEXTO);

        JPanel contenido = DelaUi.panelContenido();
        contenido.add(DelaUi.cabeceraPagina("Consultar Stock", btnActualizar), BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(BorderFactory.createLineBorder(DelaTheme.BORDE, 1, true));
        scroll.getViewport().setBackground(Color.WHITE);

        JPanel card = DelaUi.panelCard();
        card.setLayout(new BorderLayout(0, 12));
        card.add(scroll, BorderLayout.CENTER);

        lblTotal.setBorder(new EmptyBorder(8, 4, 0, 4));
        card.add(lblTotal, BorderLayout.SOUTH);

        contenido.add(card, BorderLayout.CENTER);
        add(contenido, BorderLayout.CENTER);

        controller = new StockController(this);
    }

    static void ocultarColumna(JTable tabla, int indice) {
        tabla.getColumnModel().getColumn(indice).setMinWidth(0);
        tabla.getColumnModel().getColumn(indice).setMaxWidth(0);
        tabla.getColumnModel().getColumn(indice).setPreferredWidth(0);
    }

    static void ocultarColumnaId(JTable tabla) {
        ocultarColumna(tabla, 5);
    }

    /** Se suscribe al Observer al entrar a esta pantalla. */
    public void alMostrar() {
        if (!observadorActivo) {
            inventarioService.agregarObservador(this);
            observadorActivo = true;
        }
        controller.refrescar();
    }

    /** Se desuscribe al salir de esta pantalla. */
    public void alOcultar() {
        if (observadorActivo) {
            inventarioService.quitarObservador(this);
            observadorActivo = false;
        }
    }

    public void desactivar() {
        alOcultar();
    }

    /** Callback del Observer: recarga la tabla en el hilo de Swing. */
    @Override
    public void onInventarioActualizado() {
        SwingUtilities.invokeLater(() -> controller.refrescar());
    }

    public InventarioService getInventarioService() {
        return inventarioService;
    }

    public DefaultTableModel getModelo() {
        return modelo;
    }

    public JLabel getLblTotal() {
        return lblTotal;
    }

    public JButton getBtnActualizar() {
        return btnActualizar;
    }
}
