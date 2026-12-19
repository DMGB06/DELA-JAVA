package com.dela.inventario.controlador;

import com.dela.inventario.vista.StockView;
import com.dela.inventario.vista.VistaUtil;

import java.sql.SQLException;

/** Carga la tabla de stock y el total de unidades. */
public class StockController {

    private final StockView vista;

    public StockController(StockView vista) {
        this.vista = vista;
        vista.getBtnActualizar().addActionListener(e -> refrescar());
    }

    public void refrescar() {
        try {
            VistaUtil.cargarFilas(vista.getModelo(), vista.getInventarioService().filasParaTablaStock());
            var total = vista.getInventarioService().calcularTotalUnidades();
            vista.getLblTotal().setText("Total unidades en inventario: " + total.toPlainString());
        } catch (SQLException ex) {
            VistaUtil.mostrarError(vista, "No se pudo cargar el stock:\n" + ex.getMessage());
        }
    }
}
