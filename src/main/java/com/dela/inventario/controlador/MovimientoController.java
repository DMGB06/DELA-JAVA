package com.dela.inventario.controlador;

import com.dela.inventario.modelo.Producto;
import com.dela.inventario.vista.IngresoView;
import com.dela.inventario.vista.SalidaView;
import com.dela.inventario.vista.VistaUtil;

import java.math.BigDecimal;
import java.sql.SQLException;

/**
 * Controlador compartido para ingresos y salidas.
 * esIngreso=true → IngresoView; false → SalidaView.
 */
public class MovimientoController {

    private final boolean esIngreso;
    private final IngresoView ingresoView;
    private final SalidaView salidaView;

    public MovimientoController(IngresoView vista, boolean esIngreso) {
        this.ingresoView = vista;
        this.salidaView = null;
        this.esIngreso = esIngreso;
        init();
    }

    public MovimientoController(SalidaView vista, boolean esIngreso) {
        this.ingresoView = null;
        this.salidaView = vista;
        this.esIngreso = esIngreso;
        init();
    }

    private void init() {
        cargarProductos();
        if (esIngreso) {
            ingresoView.getBtnRegistrar().addActionListener(e -> registrar());
        } else {
            salidaView.getBtnRegistrar().addActionListener(e -> registrar());
        }
    }

    /** Llena el combo con productos de la BD. */
    public void cargarProductos() {
        try {
            var productos = getServicio().listarProductos();
            if (esIngreso) {
                ingresoView.cargarProductos(productos);
            } else {
                salidaView.cargarProductos(productos);
            }
        } catch (SQLException ex) {
            mostrarError("No se pudo cargar productos:\n" + ex.getMessage());
        }
    }

    private void registrar() {
        try {
            Producto producto = esIngreso
                    ? (Producto) ingresoView.getCmbProducto().getSelectedItem()
                    : (Producto) salidaView.getCmbProducto().getSelectedItem();
            if (producto == null) {
                mostrarError("Seleccione un producto.");
                return;
            }
            String cantidadTxt = esIngreso
                    ? ingresoView.getTxtCantidad().getText().trim()
                    : salidaView.getTxtCantidad().getText().trim();
            BigDecimal cantidad = new BigDecimal(cantidadTxt);

            if (esIngreso) {
                getServicio().registrarIngreso(producto.getIdProducto(), cantidad);
                ingresoView.getTxtCantidad().setText("");
                VistaUtil.mostrarInfo(ingresoView, "Ingreso registrado correctamente.");
            } else {
                getServicio().registrarSalida(producto.getIdProducto(), cantidad);
                salidaView.getTxtCantidad().setText("");
                VistaUtil.mostrarInfo(salidaView, "Salida registrada correctamente.");
                cargarProductos(); // actualiza stock en el combo
            }
        } catch (NumberFormatException ex) {
            mostrarError("Ingrese una cantidad numérica válida.");
        } catch (IllegalArgumentException | IllegalStateException | SQLException ex) {
            mostrarError(ex.getMessage());
        }
    }

    private com.dela.inventario.servicio.InventarioService getServicio() {
        return esIngreso ? ingresoView.getInventarioService() : salidaView.getInventarioService();
    }

    private void mostrarError(String mensaje) {
        if (esIngreso) {
            VistaUtil.mostrarError(ingresoView, mensaje);
        } else {
            VistaUtil.mostrarError(salidaView, mensaje);
        }
    }
}
