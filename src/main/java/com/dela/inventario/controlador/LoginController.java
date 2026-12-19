package com.dela.inventario.controlador;

import com.dela.inventario.dao.UsuarioDAO;
import com.dela.inventario.modelo.Usuario;
import com.dela.inventario.servicio.InventarioService;
import com.dela.inventario.vista.AppPrincipalFrame;
import com.dela.inventario.vista.LoginView;
import com.dela.inventario.vista.VistaUtil;

import java.sql.SQLException;
import java.util.Optional;

/** Controlador MVC del login: valida credenciales y abre la ventana principal. */
public class LoginController {

    private final LoginView vista;

    public LoginController(LoginView vista) {
        this.vista = vista;
        vista.getBtnIngresar().addActionListener(e -> ingresar());
        vista.getRootPane().setDefaultButton(vista.getBtnIngresar()); // Enter = Ingresar
    }

    private void ingresar() {
        String usuario = vista.getTxtUsuario().getText().trim();
        String contrasena = new String(vista.getTxtContrasena().getPassword());

        if (usuario.isEmpty() || contrasena.isEmpty()) {
            VistaUtil.mostrarError(vista, "Ingrese usuario y contraseña.");
            return;
        }

        try {
            UsuarioDAO dao = new UsuarioDAO();
            Optional<Usuario> resultado = dao.autenticar(usuario, contrasena);
            if (resultado.isEmpty()) {
                VistaUtil.mostrarError(vista, "Credenciales incorrectas.");
                return;
            }
            vista.dispose();
            InventarioService servicio = new InventarioService();
            new AppPrincipalFrame(resultado.get(), servicio).setVisible(true);
        } catch (SQLException ex) {
            VistaUtil.mostrarError(vista, "Error de conexión a la base de datos:\n" + ex.getMessage());
        }
    }
}
