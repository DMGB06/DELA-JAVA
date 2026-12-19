package com.dela.inventario.vista;

import com.dela.inventario.controlador.AlertasController;
import com.dela.inventario.servicio.InventarioObserver;
import com.dela.inventario.servicio.InventarioService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

/**
 * Pantalla de alertas de stock bajo (RF06).
 * También implementa Observer.
 */
public class AlertasView extends JPanel implements InventarioObserver {

    private final InventarioService inventarioService;
    private final DefaultTableModel modelo;
    private final JTable tabla;
    private final JLabel lblResumen = new JLabel();
    private final JButton btnActualizar = DelaUi.botonSecundario("Actualizar");

    private AlertasController controller;
    private boolean observadorActivo;

    public AlertasView(InventarioService inventarioService) {
        this.inventarioService = inventarioService;
        setLayout(new BorderLayout());
        setBackground(DelaTheme.FONDO_APP);

        modelo = DelaUi.modeloTabla(new String[]{
                "Producto", "Unidad", "Stock actual", "Stock mínimo", "ID"
        });
        tabla = DelaUi.tablaEstilizada(modelo);
        StockView.ocultarColumna(tabla, 4); // oculta columna ID

        lblResumen.setFont(DelaTheme.FONT_NORMAL);
        lblResumen.setForeground(new Color(185, 28, 28)); // rojo para alertas

        JPanel contenido = DelaUi.panelContenido();
        contenido.add(DelaUi.cabeceraPagina("Alertas de stock", btnActualizar), BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(BorderFactory.createLineBorder(DelaTheme.BORDE, 1, true));
        scroll.getViewport().setBackground(Color.WHITE);

        JPanel card = DelaUi.panelCard();
        card.setLayout(new BorderLayout(0, 12));
        card.add(scroll, BorderLayout.CENTER);
        lblResumen.setBorder(new EmptyBorder(8, 4, 0, 4));
        card.add(lblResumen, BorderLayout.SOUTH);

        contenido.add(card, BorderLayout.CENTER);
        add(contenido, BorderLayout.CENTER);

        controller = new AlertasController(this);
    }

    public void alMostrar() {
        if (!observadorActivo) {
            inventarioService.agregarObservador(this);
            observadorActivo = true;
        }
        controller.refrescar();
    }

    public void alOcultar() {
        if (observadorActivo) {
            inventarioService.quitarObservador(this);
            observadorActivo = false;
        }
    }

    public void desactivar() {
        alOcultar();
    }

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

    public JLabel getLblResumen() {
        return lblResumen;
    }

    public JButton getBtnActualizar() {
        return btnActualizar;
    }
}
