package com.dela.inventario.dao;

import com.dela.inventario.modelo.Usuario;
import com.dela.inventario.util.ConexionBD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

/** DAO: login contra la tabla usuarios. */
public class UsuarioDAO {

    public Optional<Usuario> autenticar(String nombreUsuario, String contrasena) throws SQLException {
        String sql = """
                SELECT id_usuario, nombre_usuario, contrasena, nombre_completo
                FROM usuarios
                WHERE nombre_usuario = ? AND contrasena = ?
                """;
        try (Connection conn = ConexionBD.getInstancia().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nombreUsuario);
            ps.setString(2, contrasena);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapear(rs)); // login OK
                }
            }
        }
        return Optional.empty(); // credenciales incorrectas
    }

    private Usuario mapear(ResultSet rs) throws SQLException {
        return new Usuario(
                rs.getInt("id_usuario"),
                rs.getString("nombre_usuario"),
                rs.getString("contrasena"),
                rs.getString("nombre_completo")
        );
    }
}
