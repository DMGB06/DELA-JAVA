package com.dela.inventario.vista;

import com.dela.inventario.controlador.ProductoController;
import com.dela.inventario.servicio.InventarioService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;

/** Pantalla CRUD de productos (RF02). */
public class ProductoView extends JPanel {

    private final InventarioService inventarioService;
    private final DefaultTableModel modelo;
    private final JTable tabla;
    private final JTextField txtBuscar = DelaUi.campoTexto(24);
    private final JTextField txtNombre = DelaUi.campoTexto(18);
    private final JTextField txtUnidad = DelaUi.campoTexto(10);
    private final JTextField txtStock = DelaUi.campoTexto(8);
    private final JTextField txtMinimo = DelaUi.campoTexto(8);
    private final JTextField txtDescripcion = DelaUi.campoTexto(24);
    private final JButton btnNuevo = DelaUi.botonSecundario("+ Nuevo producto");
    private final JButton btnGuardar = DelaUi.botonPrimario("Guardar");
    private final JButton btnEliminar = DelaUi.botonSecundario("Eliminar");

    private final ProductoController controller;

    public ProductoView(InventarioService inventarioService) {
        this.inventarioService = inventarioService;
        setLayout(new BorderLayout());
        setBackground(DelaTheme.FONDO_APP);

        modelo = DelaUi.modeloTabla(new String[]{
                "Producto", "Unidad", "Stock actual", "Stock mínimo", "Descripción", "ID"
        });
        tabla = DelaUi.tablaEstilizada(modelo);
        // Columna ID oculta (solo se usa internamente al seleccionar fila)
        tabla.getColumnModel().getColumn(5).setMinWidth(0);
        tabla.getColumnModel().getColumn(5).setMaxWidth(0);
        tabla.getColumnModel().getColumn(5).setPreferredWidth(0);

        // Buscador en tiempo real
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(modelo);
        tabla.setRowSorter(sorter);
        txtBuscar.putClientProperty("JTextField.placeholderText", "Buscar producto...");
        txtBuscar.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            private void filtrar() {
                String texto = txtBuscar.getText().trim();
                if (texto.isEmpty()) {
                    sorter.setRowFilter(null);
                } else {
                    sorter.setRowFilter(javax.swing.RowFilter.regexFilter("(?i)" + java.util.regex.Pattern.quote(texto), 0));
                }
            }

            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                filtrar();
            }

            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                filtrar();
            }

            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                filtrar();
            }
        });

        JPanel contenido = DelaUi.panelContenido();
        contenido.add(DelaUi.cabeceraPagina("Productos", btnNuevo), BorderLayout.NORTH);

        JPanel cuerpo = new JPanel(new BorderLayout(0, 16));
        cuerpo.setOpaque(false);

        txtBuscar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(DelaTheme.BORDE, 1, true),
                new EmptyBorder(10, 12, 10, 12)
        ));
        JPanel buscarWrap = new JPanel(new BorderLayout());
        buscarWrap.setOpaque(false);
        buscarWrap.add(new JLabel(DelaIcons.icono(DelaIcons.Tipo.BUSCAR)), BorderLayout.WEST);
        buscarWrap.add(txtBuscar, BorderLayout.CENTER);

        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(BorderFactory.createLineBorder(DelaTheme.BORDE, 1, true));
        scroll.getViewport().setBackground(Color.WHITE);

        JPanel tablaCard = DelaUi.panelCard();
        tablaCard.setLayout(new BorderLayout(0, 12));
        tablaCard.add(buscarWrap, BorderLayout.NORTH);
        tablaCard.add(scroll, BorderLayout.CENTER);

        // Formulario de alta/edición
        JPanel formCard = DelaUi.panelCard();
        formCard.setLayout(new GridBagLayout());
        formCard.setBorder(BorderFactory.createCompoundBorder(
                formCard.getBorder(),
                new EmptyBorder(16, 20, 16, 20)
        ));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        agregarCampo(formCard, gbc, 0, 0, "Nombre", txtNombre);
        agregarCampo(formCard, gbc, 0, 1, "Unidad", txtUnidad);
        agregarCampo(formCard, gbc, 1, 0, "Stock inicial", txtStock);
        agregarCampo(formCard, gbc, 1, 1, "Stock mínimo", txtMinimo);
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        formCard.add(DelaUi.etiqueta("Descripción"), gbc);
        gbc.gridy = 3;
        formCard.add(txtDescripcion, gbc);

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        acciones.setOpaque(false);
        acciones.add(btnEliminar);
        acciones.add(btnGuardar);
        gbc.gridy = 4;
        gbc.insets = new Insets(14, 8, 0, 8);
        formCard.add(acciones, gbc);

        cuerpo.add(tablaCard, BorderLayout.CENTER);
        cuerpo.add(formCard, BorderLayout.SOUTH);
        contenido.add(cuerpo, BorderLayout.CENTER);
        add(contenido, BorderLayout.CENTER);

        controller = new ProductoController(this);
    }

    private void agregarCampo(JPanel panel, GridBagConstraints gbc, int col, int row, String etiqueta, JComponent campo) {
        gbc.gridx = col * 2;
        gbc.gridy = row;
        gbc.gridwidth = 1;
        panel.add(DelaUi.etiqueta(etiqueta), gbc);
        gbc.gridx = col * 2 + 1;
        gbc.weightx = 1;
        panel.add(campo, gbc);
        gbc.weightx = 0;
    }

    /** Llamado al entrar a esta sección desde el menú. */
    public void recargar() {
        controller.refrescar();
    }

    public InventarioService getInventarioService() {
        return inventarioService;
    }

    public DefaultTableModel getModelo() {
        return modelo;
    }

    public JTable getTabla() {
        return tabla;
    }

    public JTextField getTxtNombre() {
        return txtNombre;
    }

    public JTextField getTxtUnidad() {
        return txtUnidad;
    }

    public JTextField getTxtStock() {
        return txtStock;
    }

    public JTextField getTxtMinimo() {
        return txtMinimo;
    }

    public JTextField getTxtDescripcion() {
        return txtDescripcion;
    }

    public JButton getBtnNuevo() {
        return btnNuevo;
    }

    public JButton getBtnGuardar() {
        return btnGuardar;
    }

    public JButton getBtnEliminar() {
        return btnEliminar;
    }
}
