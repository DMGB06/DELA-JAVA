package com.dela.inventario.controlador;

import com.dela.inventario.modelo.Producto;
import com.dela.inventario.vista.AlertasView;
import com.dela.inventario.vista.VistaUtil;

import java.sql.SQLException;

/** Muestra productos con stock por debajo del mínimo. */
public class AlertasController {

    private final AlertasView vista;

    public AlertasController(AlertasView vista) {
        this.vista = vista;
        vista.getBtnActualizar().addActionListener(e -> refrescar());
    }

    public void refrescar() {
        try {
            var alertas = vista.getInventarioService().obtenerAlertasStockBajo();
            vista.getModelo().setRowCount(0);
            for (Producto p : alertas) {
                vista.getModelo().addRow(new Object[]{
                        p.getNombre(),
                        p.getUnidad(),
                        p.getStockActual().toPlainString(),
                        p.getStockMinimo().toPlainString(),
                        p.getIdProducto()
                });
            }
            if (alertas.isEmpty()) {
                vista.getLblResumen().setText("Sin alertas: todos los productos están sobre el stock mínimo.");
            } else {
                vista.getLblResumen().setText("Alertas activas: " + alertas.size() + " producto(s) bajo el mínimo.");
            }
        } catch (SQLException ex) {
            VistaUtil.mostrarError(vista, "No se pudieron cargar las alertas:\n" + ex.getMessage());
        }
    }
}
