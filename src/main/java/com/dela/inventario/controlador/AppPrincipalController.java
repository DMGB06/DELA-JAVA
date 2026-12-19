package com.dela.inventario.controlador;

import com.dela.inventario.vista.AppPrincipalFrame;

/** Conecta los botones del menú lateral con el cambio de pantalla. */
public class AppPrincipalController {

    private final AppPrincipalFrame frame;

    public AppPrincipalController(AppPrincipalFrame frame) {
        this.frame = frame;
        frame.getBtnProductos().addActionListener(e -> frame.mostrarSeccion(AppPrincipalFrame.CARD_PRODUCTOS));
        frame.getBtnIngreso().addActionListener(e -> frame.mostrarSeccion(AppPrincipalFrame.CARD_INGRESO));
        frame.getBtnSalida().addActionListener(e -> frame.mostrarSeccion(AppPrincipalFrame.CARD_SALIDA));
        frame.getBtnStock().addActionListener(e -> frame.mostrarSeccion(AppPrincipalFrame.CARD_STOCK));
        frame.getBtnAlertas().addActionListener(e -> frame.mostrarSeccion(AppPrincipalFrame.CARD_ALERTAS));
        frame.getBtnCerrarSesion().addActionListener(e -> frame.cerrarSesion());
    }
}
