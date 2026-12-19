package com.dela.inventario.vista;

import com.dela.inventario.controlador.AppPrincipalController;
import com.dela.inventario.modelo.Usuario;
import com.dela.inventario.servicio.InventarioService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import java.awt.*;

/**
 * Ventana principal post-login.
 * Sidebar izquierdo + CardLayout para cambiar pantallas sin abrir ventanas nuevas.
 */
public class AppPrincipalFrame extends JFrame {

    // Identificadores de cada pantalla en el CardLayout
    public static final String CARD_WELCOME = "welcome";
    public static final String CARD_PRODUCTOS = "productos";
    public static final String CARD_INGRESO = "ingreso";
    public static final String CARD_SALIDA = "salida";
    public static final String CARD_STOCK = "stock";
    public static final String CARD_ALERTAS = "alertas";

    private final Usuario usuario;
    private final InventarioService inventarioService;
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel areaContenido = new JPanel(cardLayout);

    // Botones del menú lateral
    private final JButton btnProductos = DelaUi.botonNav("Productos", DelaIcons.icono(DelaIcons.Tipo.CAJA));
    private final JButton btnIngreso = DelaUi.botonNav("Ingresos", DelaIcons.icono(DelaIcons.Tipo.INGRESO));
    private final JButton btnSalida = DelaUi.botonNav("Salidas", DelaIcons.icono(DelaIcons.Tipo.SALIDA));
    private final JButton btnStock = DelaUi.botonNav("Consultar Stock", DelaIcons.icono(DelaIcons.Tipo.BUSCAR));
    private final JButton btnAlertas = DelaUi.botonNav("Alertas", DelaIcons.icono(DelaIcons.Tipo.ALERTA));
    private final JButton btnCerrarSesion = DelaUi.botonNav("Cerrar sesión", DelaIcons.icono(DelaIcons.Tipo.SALIR));

    // Paneles de cada módulo (se crean una sola vez)
    private final ProductoView panelProductos;
    private final IngresoView panelIngreso;
    private final SalidaView panelSalida;
    private final StockView panelStock;
    private final AlertasView panelAlertas;

    public AppPrincipalFrame(Usuario usuario, InventarioService inventarioService) {
        this.usuario = usuario;
        this.inventarioService = inventarioService;

        DelaUi.configurarVentana(this, "DELA - Sistema de Inventario", 1120, 720);
        setLayout(new BorderLayout());

        panelProductos = new ProductoView(inventarioService);
        panelIngreso = new IngresoView(inventarioService);
        panelSalida = new SalidaView(inventarioService);
        panelStock = new StockView(inventarioService);
        panelAlertas = new AlertasView(inventarioService);

        add(construirSidebar(), BorderLayout.WEST);
        add(construirAreaPrincipal(), BorderLayout.CENTER);

        new AppPrincipalController(this);
        mostrarSeccion(CARD_WELCOME);
    }

    /** Construye el menú lateral izquierdo. */
    private JPanel construirSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(DelaTheme.SIDEBAR);
        sidebar.setPreferredSize(new Dimension(240, 0));
        sidebar.setBorder(new MatteBorder(0, 0, 0, 1, DelaTheme.BORDE));

        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBackground(DelaTheme.SIDEBAR);
        header.setBorder(new EmptyBorder(24, 20, 20, 20));
        header.add(DelaUi.logoMarca(false));

        JPanel nav = new JPanel();
        nav.setLayout(new BoxLayout(nav, BoxLayout.Y_AXIS));
        nav.setBackground(DelaTheme.SIDEBAR);
        nav.setBorder(new EmptyBorder(8, 12, 12, 12));

        for (JButton btn : new JButton[]{btnProductos, btnIngreso, btnSalida, btnStock, btnAlertas}) {
            btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
            nav.add(btn);
            nav.add(Box.createVerticalStrut(4));
        }

        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(DelaTheme.SIDEBAR);
        footer.setBorder(new EmptyBorder(12, 12, 20, 12));
        btnCerrarSesion.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        footer.add(btnCerrarSesion, BorderLayout.SOUTH);

        sidebar.add(header, BorderLayout.NORTH);
        sidebar.add(nav, BorderLayout.CENTER);
        sidebar.add(footer, BorderLayout.SOUTH);
        return sidebar;
    }

    /** Área derecha con CardLayout (cambia pantalla sin nueva ventana). */
    private JPanel construirAreaPrincipal() {
        JPanel area = new JPanel(new BorderLayout());
        area.setBackground(DelaTheme.FONDO_APP);

        areaContenido.setBackground(DelaTheme.FONDO_APP);
        areaContenido.add(new WelcomePanel(), CARD_WELCOME);
        areaContenido.add(panelProductos, CARD_PRODUCTOS);
        areaContenido.add(panelIngreso, CARD_INGRESO);
        areaContenido.add(panelSalida, CARD_SALIDA);
        areaContenido.add(panelStock, CARD_STOCK);
        areaContenido.add(panelAlertas, CARD_ALERTAS);

        area.add(areaContenido, BorderLayout.CENTER);
        return area;
    }

    /** Cambia la pantalla visible y recarga datos si hace falta. */
    public void mostrarSeccion(String card) {
        // Observer: Stock y Alertas solo escuchan cuando están visibles
        if (CARD_STOCK.equals(card)) {
            panelStock.alMostrar();
        } else {
            panelStock.alOcultar();
        }
        if (CARD_ALERTAS.equals(card)) {
            panelAlertas.alMostrar();
        } else {
            panelAlertas.alOcultar();
        }
        // Recargar combos/tablas al entrar a cada sección
        if (CARD_INGRESO.equals(card)) {
            panelIngreso.recargar();
        }
        if (CARD_SALIDA.equals(card)) {
            panelSalida.recargar();
        }
        if (CARD_PRODUCTOS.equals(card)) {
            panelProductos.recargar();
        }

        cardLayout.show(areaContenido, card);
        resaltarNav(card);
    }

    private void resaltarNav(String card) {
        JButton activo = switch (card) {
            case CARD_PRODUCTOS -> btnProductos;
            case CARD_INGRESO -> btnIngreso;
            case CARD_SALIDA -> btnSalida;
            case CARD_STOCK -> btnStock;
            case CARD_ALERTAS -> btnAlertas;
            default -> null;
        };
        if (activo != null) {
            DelaUi.marcarNavActivo(activo, btnProductos, btnIngreso, btnSalida, btnStock, btnAlertas);
        } else {
            // Pantalla de bienvenida: ningún botón activo
            DelaUi.marcarNavActivo(btnProductos, btnIngreso, btnSalida, btnStock, btnAlertas);
            btnProductos.setBackground(DelaTheme.SIDEBAR);
            btnProductos.setFont(DelaTheme.FONT_NORMAL);
        }
    }

    public void cerrarSesion() {
        panelStock.desactivar();
        panelAlertas.desactivar();
        dispose();
        new LoginView().setVisible(true);
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public InventarioService getInventarioService() {
        return inventarioService;
    }

    public JButton getBtnProductos() {
        return btnProductos;
    }

    public JButton getBtnIngreso() {
        return btnIngreso;
    }

    public JButton getBtnSalida() {
        return btnSalida;
    }

    public JButton getBtnStock() {
        return btnStock;
    }

    public JButton getBtnAlertas() {
        return btnAlertas;
    }

    public JButton getBtnCerrarSesion() {
        return btnCerrarSesion;
    }

    public String getCardWelcome() {
        return CARD_WELCOME;
    }
}
