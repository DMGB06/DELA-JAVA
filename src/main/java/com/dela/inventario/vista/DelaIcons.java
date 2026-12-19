package com.dela.inventario.vista;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Path2D;

/**
 * Iconos dibujados con Java2D (no emojis).
 * Funcionan bien en Swing/Windows.
 */
public final class DelaIcons {

    public enum Tipo {
        CAJA, INGRESO, SALIDA, BUSCAR, ALERTA, SALIR, OJO, OJO_CERRADO, INFO
    }

    private DelaIcons() {
    }

    public static Icon icono(Tipo tipo) {
        return icono(tipo, 18, DelaTheme.TEXTO);
    }

    /** Crea un icono del tamaño y color indicados. */
    public static Icon icono(Tipo tipo, int size, Color color) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
                g2.translate(x, y);
                g2.setColor(color);
                g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                switch (tipo) {
                    case CAJA -> dibujarCaja(g2, size);
                    case INGRESO -> dibujarFlecha(g2, size, true);
                    case SALIDA -> dibujarFlecha(g2, size, false);
                    case BUSCAR -> dibujarLupa(g2, size);
                    case ALERTA -> dibujarCampana(g2, size);
                    case SALIR -> dibujarSalir(g2, size);
                    case OJO -> dibujarOjo(g2, size, true);
                    case OJO_CERRADO -> dibujarOjo(g2, size, false);
                    case INFO -> dibujarInfo(g2, size);
                }
                g2.dispose();
            }

            @Override
            public int getIconWidth() {
                return size;
            }

            @Override
            public int getIconHeight() {
                return size;
            }
        };
    }

    public static Icon iconoGrande(Tipo tipo, Color color) {
        return icono(tipo, 48, color);
    }

    private static void dibujarCaja(Graphics2D g2, int s) {
        int m = s / 6;
        g2.drawRoundRect(m, m + 2, s - m * 2, s - m * 2 - 2, 3, 3);
        g2.drawLine(m + 3, m + 2, s / 2, m - 1);
        g2.drawLine(s / 2, m - 1, s - m - 3, m + 2);
    }

    private static void dibujarFlecha(Graphics2D g2, int s, boolean abajo) {
        int cx = s / 2;
        int cy = s / 2;
        if (abajo) {
            g2.drawLine(cx, cy - 5, cx, cy + 4);
            g2.drawLine(cx - 4, cy, cx, cy + 5);
            g2.drawLine(cx + 4, cy, cx, cy + 5);
            g2.drawRect(s / 2 - 5, s / 2 + 2, 10, 5);
        } else {
            g2.drawLine(cx, cy + 5, cx, cy - 4);
            g2.drawLine(cx - 4, cy, cx, cy - 5);
            g2.drawLine(cx + 4, cy, cx, cy - 5);
            g2.drawRect(s / 2 - 5, s / 2 - 7, 10, 5);
        }
    }

    private static void dibujarLupa(Graphics2D g2, int s) {
        g2.drawOval(3, 3, s - 9, s - 9);
        g2.drawLine(s - 7, s - 7, s - 3, s - 3);
    }

    private static void dibujarCampana(Graphics2D g2, int s) {
        Path2D campana = new Path2D.Float();
        campana.moveTo(s / 2.0, 3);
        campana.curveTo(s - 3, 3, s - 3, s / 2.0, s - 4, s / 2.0 + 2);
        campana.lineTo(4, s / 2.0 + 2);
        campana.curveTo(3, s / 2.0, 3, 3, s / 2.0, 3);
        g2.draw(campana);
        g2.drawLine(s / 2 - 3, s - 4, s / 2 + 3, s - 4);
    }

    private static void dibujarSalir(Graphics2D g2, int s) {
        g2.drawRect(3, 4, s / 2 - 1, s - 8);
        g2.drawLine(s / 2 + 2, s / 2, s - 3, s / 2);
        g2.drawLine(s - 6, s / 2 - 3, s - 3, s / 2);
        g2.drawLine(s - 6, s / 2 + 3, s - 3, s / 2);
    }

    private static void dibujarOjo(Graphics2D g2, int s, boolean abierto) {
        g2.drawOval(2, s / 2 - 3, s - 4, 6);
        if (abierto) {
            g2.fillOval(s / 2 - 2, s / 2 - 2, 4, 4);
        } else {
            g2.drawLine(3, s - 4, s - 3, 4);
        }
    }

    private static void dibujarInfo(Graphics2D g2, int s) {
        g2.drawOval(2, 2, s - 4, s - 4);
        g2.drawLine(s / 2, s / 2 - 1, s / 2, s - 5);
        g2.fillOval(s / 2 - 1, 5, 2, 2);
    }
}
