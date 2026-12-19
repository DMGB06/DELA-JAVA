package com.dela.inventario.util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Singleton: una sola instancia con la config de MySQL.
 * Lee credenciales desde database.properties en resources.
 */
public final class ConexionBD {

    private static ConexionBD instancia;
    private final String url;
    private final String user;
    private final String password;

    /** Constructor privado: solo se crea desde getInstancia(). */
    private ConexionBD() {
        Properties props = new Properties();
        // Abre database.properties del classpath (src/main/resources)
        try (InputStream in = getClass().getClassLoader().getResourceAsStream("database.properties")) {
            if (in == null) {
                throw new IllegalStateException("No se encontró database.properties");
            }
            props.load(in); // carga clave=valor del archivo
        } catch (IOException e) {
            throw new IllegalStateException("Error al leer database.properties", e);
        }
        url = props.getProperty("db.url");
        user = props.getProperty("db.user");
        password = props.getProperty("db.password", ""); // vacío si no hay contraseña
    }

    /** Devuelve la única instancia (patrón Singleton). */
    public static synchronized ConexionBD getInstancia() {
        if (instancia == null) {
            instancia = new ConexionBD();
        }
        return instancia;
    }

    /** Abre una conexión JDBC nueva (se cierra con try-with-resources en los DAO). */
    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }
}
