package com.dela.inventario.vista;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/** Pantalla de bienvenida al entrar al sistema. */
public class WelcomePanel extends JPanel {

    public WelcomePanel() {
        setLayout(new GridBagLayout());
        setBackground(DelaTheme.FONDO_APP);

        JPanel centro = new JPanel();
        centro.setLayout(new BoxLayout(centro, BoxLayout.Y_AXIS));
        centro.setOpaque(false);
        centro.setBorder(new EmptyBorder(40, 40, 40, 40));

        // Círculo gris de fondo para el icono
        JPanel circulo = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(241, 245, 249));
                int d = Math.min(getWidth(), getHeight()) - 8;
                g2.fillOval((getWidth() - d) / 2, (getHeight() - d) / 2, d, d);
                g2.dispose();
            }
        };
        circulo.setOpaque(false);
        circulo.setPreferredSize(new Dimension(160, 160));
        circulo.setMaximumSize(new Dimension(160, 160));
        circulo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel icono = new JLabel(DelaIcons.iconoGrande(DelaIcons.Tipo.CAJA, DelaTheme.PRIMARIO));
        circulo.add(icono);

        centro.add(circulo);
        centro.add(Box.createVerticalStrut(20));
        centro.add(DelaUi.logoMarcaTexto(true));
        centro.add(Box.createVerticalStrut(28));

        JSeparator linea = new JSeparator();
        linea.setMaximumSize(new Dimension(320, 1));
        linea.setForeground(DelaTheme.BORDE);
        linea.setAlignmentX(Component.CENTER_ALIGNMENT);
        centro.add(linea);
        centro.add(Box.createVerticalStrut(20));

        JLabel bienvenida = new JLabel("Bienvenido al sistema de inventario DELA.");
        bienvenida.setFont(DelaTheme.FONT_NORMAL);
        bienvenida.setForeground(DelaTheme.TEXTO);
        bienvenida.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel instruccion = new JLabel("Seleccione una opción del menú para comenzar.");
        instruccion.setFont(DelaTheme.FONT_NORMAL);
        instruccion.setForeground(DelaTheme.TEXTO_MUTED);
        instruccion.setAlignmentX(Component.CENTER_ALIGNMENT);

        centro.add(bienvenida);
        centro.add(Box.createVerticalStrut(6));
        centro.add(instruccion);

        add(centro);
    }
}
