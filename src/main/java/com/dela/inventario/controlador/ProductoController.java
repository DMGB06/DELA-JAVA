package com.dela.inventario.controlador;

import com.dela.inventario.modelo.Producto;
import com.dela.inventario.vista.ProductoView;
import com.dela.inventario.vista.VistaUtil;

import javax.swing.event.ListSelectionListener;
import java.math.BigDecimal;
import java.sql.SQLException;

/** CRUD de productos: nuevo, guardar, eliminar y selección en tabla. */
public class ProductoController {

    private final ProductoView vista;
    private Integer idSeleccionado; // null = modo crear, con valor = modo editar

    public ProductoController(ProductoView vista) {
        this.vista = vista;
        vista.getBtnNuevo().addActionListener(e -> limpiarFormulario());
        vista.getBtnGuardar().addActionListener(e -> guardar());
        vista.getBtnEliminar().addActionListener(e -> eliminar());
        vista.getTabla().getSelectionModel().addListSelectionListener(seleccionarFila());
        refrescar();
    }

    /** Al hacer clic en una fila, carga los datos en el formulario. */
    private ListSelectionListener seleccionarFila() {
        return e -> {
            if (e.getValueIsAdjusting()) {
                return; // evita doble evento al seleccionar
            }
            int fila = vista.getTabla().getSelectedRow();
            if (fila < 0) {
                return;
            }
            int modelRow = vista.getTabla().convertRowIndexToModel(fila); // respeta filtro del buscador
            idSeleccionado = Integer.parseInt(vista.getModelo().getValueAt(modelRow, 5).toString());
            vista.getTxtNombre().setText(vista.getModelo().getValueAt(modelRow, 0).toString());
            vista.getTxtUnidad().setText(vista.getModelo().getValueAt(modelRow, 1).toString());
            vista.getTxtStock().setText(vista.getModelo().getValueAt(modelRow, 2).toString());
            vista.getTxtMinimo().setText(vista.getModelo().getValueAt(modelRow, 3).toString());
            vista.getTxtDescripcion().setText(vista.getModelo().getValueAt(modelRow, 4).toString());
        };
    }

    public void refrescar() {
        try {
            VistaUtil.cargarFilas(vista.getModelo(), vista.getInventarioService().filasParaTablaStock());
        } catch (SQLException ex) {
            VistaUtil.mostrarError(vista, "No se pudo cargar productos:\n" + ex.getMessage());
        }
    }

    private void limpiarFormulario() {
        idSeleccionado = null;
        vista.getTabla().clearSelection();
        vista.getTxtNombre().setText("");
        vista.getTxtUnidad().setText("");
        vista.getTxtStock().setText("");
        vista.getTxtMinimo().setText("");
        vista.getTxtDescripcion().setText("");
    }

    private void guardar() {
        try {
            Producto producto = leerFormulario();
            if (idSeleccionado == null) {
                vista.getInventarioService().registrarProducto(producto);
                VistaUtil.mostrarInfo(vista, "Producto registrado correctamente.");
            } else {
                producto.setIdProducto(idSeleccionado);
                vista.getInventarioService().actualizarProducto(producto);
                VistaUtil.mostrarInfo(vista, "Producto actualizado correctamente.");
            }
            limpiarFormulario();
            refrescar();
        } catch (IllegalArgumentException | SQLException ex) {
            VistaUtil.mostrarError(vista, ex.getMessage());
        }
    }

    private void eliminar() {
        if (idSeleccionado == null) {
            VistaUtil.mostrarError(vista, "Seleccione un producto para eliminar.");
            return;
        }
        int confirm = javax.swing.JOptionPane.showConfirmDialog(
                vista, "¿Eliminar el producto seleccionado?", "Confirmar",
                javax.swing.JOptionPane.YES_NO_OPTION);
        if (confirm != javax.swing.JOptionPane.YES_OPTION) {
            return;
        }
        try {
            vista.getInventarioService().eliminarProducto(idSeleccionado);
            VistaUtil.mostrarInfo(vista, "Producto eliminado.");
            limpiarFormulario();
            refrescar();
        } catch (SQLException ex) {
            VistaUtil.mostrarError(vista, ex.getMessage());
        }
    }

    /** Lee y valida los campos del formulario. */
    private Producto leerFormulario() {
        String nombre = vista.getTxtNombre().getText().trim();
        String unidad = vista.getTxtUnidad().getText().trim();
        String stockTxt = vista.getTxtStock().getText().trim();
        String minimoTxt = vista.getTxtMinimo().getText().trim();
        String descripcion = vista.getTxtDescripcion().getText().trim();

        if (nombre.isEmpty() || unidad.isEmpty() || stockTxt.isEmpty() || minimoTxt.isEmpty()) {
            throw new IllegalArgumentException("Complete nombre, unidad, stock y stock mínimo.");
        }

        BigDecimal stock = new BigDecimal(stockTxt);
        BigDecimal minimo = new BigDecimal(minimoTxt);
        if (stock.compareTo(BigDecimal.ZERO) < 0 || minimo.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Los valores de stock no pueden ser negativos.");
        }

        return new Producto(0, nombre, unidad, stock, minimo, descripcion);
    }
}
