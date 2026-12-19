package com.dela.inventario.vista;

import com.dela.inventario.controlador.LoginController;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/** Pantalla de login (RF01). */
public class LoginView extends JFrame {

    private final JTextField txtUsuario = DelaUi.campoTexto(20);
    private final JPasswordField txtContrasena = DelaUi.campoPassword(20);
    private final JButton btnIngresar = DelaUi.botonPrimario("Ingresar");
    private final JToggleButton btnVerPassword = new JToggleButton(DelaIcons.icono(DelaIcons.Tipo.OJO));

    public LoginView() {
        DelaUi.configurarVentana(this, "Sistema de Inventario DELA", 520, 640);
        getContentPane().setLayout(new BorderLayout());
        getContentPane().setBackground(DelaTheme.FONDO_APP);

        JPanel centro = new JPanel(new GridBagLayout());
        centro.setOpaque(false);
        centro.setBorder(new EmptyBorder(40, 40, 20, 40));

        // Tarjeta central con formulario
        JPanel card = DelaUi.panelCard();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setPreferredSize(new Dimension(400, 460));

        // Icono dentro de círculo
        JPanel iconWrap = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(241, 245, 249));
                int d = 72;
                g2.fillOval((getWidth() - d) / 2, (getHeight() - d) / 2, d, d);
                g2.dispose();
            }
        };
        iconWrap.setOpaque(false);
        iconWrap.setPreferredSize(new Dimension(80, 80));
        iconWrap.setMaximumSize(new Dimension(80, 80));
        iconWrap.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel icono = new JLabel(DelaIcons.icono(DelaIcons.Tipo.CAJA, 32, DelaTheme.PRIMARIO));
        iconWrap.add(icono);

        JLabel titulo = new JLabel("Sistema de Inventario DELA");
        titulo.setFont(DelaTheme.FONT_SUBTITULO);
        titulo.setForeground(DelaTheme.TEXTO);
        titulo.setAlignmentX(Component.CENTER_ALIGNMENT);

        card.add(iconWrap);
        card.add(Box.createVerticalStrut(16));
        card.add(titulo);
        card.add(Box.createVerticalStrut(28));
        card.add(campoConEtiqueta("Usuario", txtUsuario, "Ingrese su usuario"));
        card.add(Box.createVerticalStrut(14));
        card.add(campoPasswordConEtiqueta());
        card.add(Box.createVerticalStrut(24));

        btnIngresar.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnIngresar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        card.add(btnIngresar);

        centro.add(card);

        // Pie con versión
        JPanel pie = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 8));
        pie.setOpaque(false);
        pie.setBorder(new EmptyBorder(0, 24, 16, 24));
        pie.setBackground(DelaTheme.FONDO_APP);
        JLabel version = new JLabel("Versión 1.0.0", DelaIcons.icono(DelaIcons.Tipo.INFO, 14, DelaTheme.TEXTO_MUTED), SwingConstants.LEFT);
        version.setFont(DelaTheme.FONT_SMALL);
        version.setForeground(DelaTheme.TEXTO_MUTED);
        pie.add(version);

        add(centro, BorderLayout.CENTER);
        add(pie, BorderLayout.SOUTH);

        // Mostrar/ocultar contraseña
        btnVerPassword.setSelectedIcon(DelaIcons.icono(DelaIcons.Tipo.OJO_CERRADO));
        btnVerPassword.setFocusPainted(false);
        btnVerPassword.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
        btnVerPassword.setContentAreaFilled(false);
        btnVerPassword.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnVerPassword.addActionListener(e -> {
            txtContrasena.setEchoChar(btnVerPassword.isSelected() ? (char) 0 : '•');
        });

        new LoginController(this);
    }

    private JPanel campoConEtiqueta(String etiqueta, JTextField campo, String placeholder) {
        JPanel panel = new JPanel(new BorderLayout(0, 6));
        panel.setOpaque(false);
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 68));
        panel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lbl = DelaUi.etiqueta(etiqueta);
        campo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(DelaTheme.BORDE, 1, true),
                new EmptyBorder(10, 12, 10, 12)
        ));
        if (campo.getText().isEmpty()) {
            campo.putClientProperty("JTextField.placeholderText", placeholder);
        }
        panel.add(lbl, BorderLayout.NORTH);
        panel.add(campo, BorderLayout.CENTER);
        return panel;
    }

    private JPanel campoPasswordConEtiqueta() {
        JPanel panel = new JPanel(new BorderLayout(0, 6));
        panel.setOpaque(false);
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 68));
        panel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lbl = DelaUi.etiqueta("Contraseña");
        txtContrasena.setEchoChar('•');
        txtContrasena.putClientProperty("JTextField.placeholderText", "Ingrese su contraseña");
        txtContrasena.setBorder(new EmptyBorder(10, 12, 10, 4));

        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setBackground(Color.WHITE);
        wrap.setBorder(BorderFactory.createLineBorder(DelaTheme.BORDE, 1, true));
        wrap.add(txtContrasena, BorderLayout.CENTER);
        wrap.add(btnVerPassword, BorderLayout.EAST);

        panel.add(lbl, BorderLayout.NORTH);
        panel.add(wrap, BorderLayout.CENTER);
        return panel;
    }

    public JTextField getTxtUsuario() {
        return txtUsuario;
    }

    public JPasswordField getTxtContrasena() {
        return txtContrasena;
    }

    public JButton getBtnIngresar() {
        return btnIngresar;
    }
}
