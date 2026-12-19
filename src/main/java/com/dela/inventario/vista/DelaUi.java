package com.dela.inventario.vista;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.border.MatteBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;

/** Fábrica de componentes Swing con el estilo DELA (botones, tablas, paneles). */
public final class DelaUi {

    private DelaUi() {
    }

    /** Activa FlatLaf; si falla usa el look del sistema. */
    public static void aplicarTema() {
        try {
            com.formdev.flatlaf.FlatLightLaf.setup();
            UIManager.put("Component.arc", 10);
            UIManager.put("Button.arc", 10);
            UIManager.put("TextComponent.arc", 8);
            UIManager.put("ScrollBar.width", 10);
        } catch (Exception ex) {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
            }
        }
    }

    public static void configurarVentana(JFrame frame, String titulo, int ancho, int alto) {
        frame.setTitle(titulo);
        frame.setSize(ancho, alto);
        frame.setLocationRelativeTo(null);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.getContentPane().setBackground(DelaTheme.FONDO_APP);
    }

    /** Panel blanco con borde redondeado (tarjeta). */
    public static JPanel panelCard() {
        JPanel p = new JPanel();
        p.setBackground(DelaTheme.FONDO_CARD);
        p.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(DelaTheme.BORDE, 1, true),
                new EmptyBorder(20, 24, 20, 24)
        ));
        return p;
    }

    /** Contenedor principal de cada pantalla con padding. */
    public static JPanel panelContenido() {
        JPanel p = new JPanel(new BorderLayout(0, 16));
        p.setBackground(DelaTheme.FONDO_APP);
        p.setBorder(new EmptyBorder(24, 28, 24, 28));
        return p;
    }

    public static JLabel tituloPagina(String texto) {
        JLabel lbl = new JLabel(texto);
        lbl.setFont(DelaTheme.FONT_TITULO);
        lbl.setForeground(DelaTheme.TEXTO);
        return lbl;
    }

    public static JLabel subtitulo(String texto) {
        JLabel lbl = new JLabel(texto);
        lbl.setFont(DelaTheme.FONT_SUBTITULO);
        lbl.setForeground(DelaTheme.TEXTO);
        return lbl;
    }

    public static JLabel etiqueta(String texto) {
        JLabel lbl = new JLabel(texto);
        lbl.setFont(DelaTheme.FONT_NORMAL);
        lbl.setForeground(DelaTheme.TEXTO);
        return lbl;
    }

    public static JTextField campoTexto(int columnas) {
        JTextField txt = new JTextField(columnas);
        txt.setFont(DelaTheme.FONT_NORMAL);
        return txt;
    }

    public static JPasswordField campoPassword(int columnas) {
        JPasswordField txt = new JPasswordField(columnas);
        txt.setFont(DelaTheme.FONT_NORMAL);
        return txt;
    }

    /** Botón azul principal (Guardar, Ingresar...). */
    public static JButton botonPrimario(String texto) {
        JButton btn = new JButton(texto);
        btn.setFont(DelaTheme.FONT_NORMAL.deriveFont(Font.BOLD));
        btn.setBackground(DelaTheme.PRIMARIO);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setBorder(new EmptyBorder(10, 18, 10, 18));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.putClientProperty("JButton.buttonType", "default");
        return btn;
    }

    /** Botón con borde gris (secundario). */
    public static JButton botonSecundario(String texto) {
        JButton btn = new JButton(texto);
        btn.setFont(DelaTheme.FONT_NORMAL);
        btn.setBackground(DelaTheme.FONDO_CARD);
        btn.setForeground(DelaTheme.TEXTO);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(DelaTheme.BORDE, 1, true),
                new EmptyBorder(8, 16, 8, 16)
        ));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    /** Botón del menú lateral con icono. */
    public static JButton botonNav(String texto, Icon icono) {
        JButton btn = new JButton(texto, icono);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setIconTextGap(12);
        btn.setFont(DelaTheme.FONT_NORMAL);
        btn.setBackground(DelaTheme.SIDEBAR);
        btn.setForeground(DelaTheme.TEXTO);
        btn.setFocusPainted(false);
        btn.setBorder(new EmptyBorder(12, 16, 12, 16));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setOpaque(true);
        return btn;
    }

    /** Resalta el botón del menú que está activo. */
    public static void marcarNavActivo(JButton activo, JButton... inactivos) {
        activo.setBackground(DelaTheme.NAV_ACTIVO);
        activo.setFont(DelaTheme.FONT_NORMAL.deriveFont(Font.BOLD));
        for (JButton btn : inactivos) {
            btn.setBackground(DelaTheme.SIDEBAR);
            btn.setFont(DelaTheme.FONT_NORMAL);
        }
    }

    /** Tabla con filas altas y encabezado gris. */
    public static JTable tablaEstilizada(DefaultTableModel modelo) {
        JTable tabla = new JTable(modelo);
        tabla.setFont(DelaTheme.FONT_NORMAL);
        tabla.setRowHeight(36);
        tabla.setShowGrid(false);
        tabla.setIntercellSpacing(new Dimension(0, 0));
        tabla.setSelectionBackground(new Color(226, 239, 255));
        tabla.setSelectionForeground(DelaTheme.TEXTO);

        JTableHeader header = tabla.getTableHeader();
        header.setFont(DelaTheme.FONT_NORMAL.deriveFont(Font.BOLD));
        header.setBackground(DelaTheme.HEADER_TABLA);
        header.setForeground(DelaTheme.TEXTO_MUTED);
        header.setBorder(new MatteBorder(0, 0, 1, 0, DelaTheme.BORDE));
        header.setReorderingAllowed(false);

        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer();
        renderer.setBorder(new EmptyBorder(0, 12, 0, 12));
        tabla.setDefaultRenderer(Object.class, renderer);
        return tabla;
    }

    /** Fila con título a la izquierda y botón opcional a la derecha. */
    public static JPanel cabeceraPagina(String titulo, JComponent accionDerecha) {
        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);
        row.add(tituloPagina(titulo), BorderLayout.WEST);
        if (accionDerecha != null) {
            row.add(accionDerecha, BorderLayout.EAST);
        }
        return row;
    }

    /** Logo DELA con icono para sidebar o login. */
    public static JPanel logoMarca(boolean grande) {
        JPanel wrap = new JPanel();
        wrap.setLayout(new BoxLayout(wrap, BoxLayout.Y_AXIS));
        wrap.setOpaque(false);

        JLabel icono = new JLabel(grande
                ? DelaIcons.iconoGrande(DelaIcons.Tipo.CAJA, DelaTheme.PRIMARIO)
                : DelaIcons.icono(DelaIcons.Tipo.CAJA));
        icono.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel marca = new JLabel("DELA");
        marca.setFont(DelaTheme.FONT_LOGO.deriveFont(grande ? 28f : 20f));
        marca.setForeground(DelaTheme.PRIMARIO);
        marca.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel sub = new JLabel("SISTEMA DE INVENTARIO");
        sub.setFont(DelaTheme.FONT_SMALL);
        sub.setForeground(DelaTheme.TEXTO_MUTED);
        sub.setAlignmentX(Component.CENTER_ALIGNMENT);

        wrap.add(icono);
        wrap.add(Box.createVerticalStrut(8));
        wrap.add(marca);
        wrap.add(Box.createVerticalStrut(4));
        wrap.add(sub);
        return wrap;
    }

    /** Solo texto DELA (sin icono, para pantalla de bienvenida). */
    public static JPanel logoMarcaTexto(boolean grande) {
        JPanel wrap = new JPanel();
        wrap.setLayout(new BoxLayout(wrap, BoxLayout.Y_AXIS));
        wrap.setOpaque(false);

        JLabel marca = new JLabel("DELA");
        marca.setFont(DelaTheme.FONT_LOGO.deriveFont(grande ? 28f : 20f));
        marca.setForeground(DelaTheme.PRIMARIO);
        marca.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel sub = new JLabel("SISTEMA DE INVENTARIO");
        sub.setFont(DelaTheme.FONT_SMALL);
        sub.setForeground(DelaTheme.TEXTO_MUTED);
        sub.setAlignmentX(Component.CENTER_ALIGNMENT);

        wrap.add(marca);
        wrap.add(Box.createVerticalStrut(4));
        wrap.add(sub);
        return wrap;
    }

    public static void mostrarError(Component parent, String mensaje) {
        JOptionPane.showMessageDialog(parent, mensaje, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void mostrarInfo(Component parent, String mensaje) {
        JOptionPane.showMessageDialog(parent, mensaje, "Información", JOptionPane.INFORMATION_MESSAGE);
    }

    public static DefaultTableModel modeloTabla(String[] columnas) {
        return new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    public static void cargarFilas(DefaultTableModel modelo, java.util.List<String[]> filas) {
        modelo.setRowCount(0);
        for (String[] fila : filas) {
            modelo.addRow(fila);
        }
    }
}
