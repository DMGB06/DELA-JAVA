package com.dela.inventario.vista;

import com.dela.inventario.controlador.MovimientoController;
import com.dela.inventario.modelo.Producto;
import com.dela.inventario.servicio.InventarioService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

/** Pantalla para registrar ingresos de stock (RF03). */
public class IngresoView extends JPanel {

    private final InventarioService inventarioService;
    private final JComboBox<Producto> cmbProducto = new JComboBox<>();
    private final JTextField txtCantidad = DelaUi.campoTexto(12);
    private final JButton btnRegistrar = DelaUi.botonPrimario("Registrar ingreso");

    private MovimientoController controller;

    public IngresoView(InventarioService inventarioService) {
        this.inventarioService = inventarioService;
        setLayout(new BorderLayout());
        setBackground(DelaTheme.FONDO_APP);

        JPanel contenido = DelaUi.panelContenido();
        contenido.add(DelaUi.cabeceraPagina("Registrar ingreso", null), BorderLayout.NORTH);

        JPanel card = DelaUi.panelCard();
        card.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 12, 10, 12);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        cmbProducto.setFont(DelaTheme.FONT_NORMAL);
        txtCantidad.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(DelaTheme.BORDE, 1, true),
                new EmptyBorder(10, 12, 10, 12)
        ));

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0;
        card.add(DelaUi.etiqueta("Producto"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1;
        card.add(cmbProducto, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0;
        card.add(DelaUi.etiqueta("Cantidad"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1;
        card.add(txtCantidad, gbc);

        gbc.gridx = 1;
        gbc.gridy = 2;
        gbc.insets = new Insets(20, 12, 4, 12);
        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        acciones.setOpaque(false);
        acciones.add(btnRegistrar);
        card.add(acciones, gbc);

        contenido.add(card, BorderLayout.NORTH);
        add(contenido, BorderLayout.CENTER);

        controller = new MovimientoController(this, true); // true = es ingreso
    }

    public void recargar() {
        controller.cargarProductos();
    }

    /** Llena el combo y define cómo se muestra cada producto. */
    public void cargarProductos(List<Producto> productos) {
        cmbProducto.removeAllItems();
        for (Producto producto : productos) {
            cmbProducto.addItem(producto);
        }
        cmbProducto.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Producto p) {
                    setText(p.getIdProducto() + " — " + p.getNombre());
                }
                return this;
            }
        });
    }

    public InventarioService getInventarioService() {
        return inventarioService;
    }

    public JComboBox<Producto> getCmbProducto() {
        return cmbProducto;
    }

    public JTextField getTxtCantidad() {
        return txtCantidad;
    }

    public JButton getBtnRegistrar() {
        return btnRegistrar;
    }
}
