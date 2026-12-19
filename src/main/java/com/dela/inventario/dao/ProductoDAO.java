package com.dela.inventario.dao;

import com.dela.inventario.modelo.Producto;
import com.dela.inventario.util.ConexionBD;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** DAO: acceso JDBC a la tabla productos. Solo SQL, sin lógica de negocio. */
public class ProductoDAO {

    public List<Producto> listarTodos() throws SQLException {
        String sql = """
                SELECT id_producto, nombre, unidad, stock_actual, stock_minimo, descripcion
                FROM productos
                ORDER BY nombre
                """;
        List<Producto> productos = new ArrayList<>();
        try (Connection conn = ConexionBD.getInstancia().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                productos.add(mapear(rs));
            }
        }
        return productos;
    }

    public Optional<Producto> buscarPorId(int id) throws SQLException {
        String sql = """
                SELECT id_producto, nombre, unidad, stock_actual, stock_minimo, descripcion
                FROM productos WHERE id_producto = ?
                """;
        try (Connection conn = ConexionBD.getInstancia().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id); // ? evita SQL injection
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapear(rs));
                }
            }
        }
        return Optional.empty();
    }

    public void insertar(Producto producto) throws SQLException {
        String sql = """
                INSERT INTO productos (nombre, unidad, stock_actual, stock_minimo, descripcion)
                VALUES (?, ?, ?, ?, ?)
                """;
        try (Connection conn = ConexionBD.getInstancia().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, producto.getNombre());
            ps.setString(2, producto.getUnidad());
            ps.setBigDecimal(3, producto.getStockActual());
            ps.setBigDecimal(4, producto.getStockMinimo());
            ps.setString(5, producto.getDescripcion());
            ps.executeUpdate();
            // recupera el ID autogenerado por MySQL
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    producto.setIdProducto(keys.getInt(1));
                }
            }
        }
    }

    public void actualizar(Producto producto) throws SQLException {
        String sql = """
                UPDATE productos
                SET nombre = ?, unidad = ?, stock_actual = ?, stock_minimo = ?, descripcion = ?
                WHERE id_producto = ?
                """;
        try (Connection conn = ConexionBD.getInstancia().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, producto.getNombre());
            ps.setString(2, producto.getUnidad());
            ps.setBigDecimal(3, producto.getStockActual());
            ps.setBigDecimal(4, producto.getStockMinimo());
            ps.setString(5, producto.getDescripcion());
            ps.setInt(6, producto.getIdProducto());
            ps.executeUpdate();
        }
    }

    public void eliminar(int idProducto) throws SQLException {
        String sql = "DELETE FROM productos WHERE id_producto = ?";
        try (Connection conn = ConexionBD.getInstancia().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idProducto);
            ps.executeUpdate();
        }
    }

    /** Solo actualiza stock_actual (usado en ingresos y salidas). */
    public void actualizarStock(int idProducto, BigDecimal nuevoStock) throws SQLException {
        String sql = "UPDATE productos SET stock_actual = ? WHERE id_producto = ?";
        try (Connection conn = ConexionBD.getInstancia().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBigDecimal(1, nuevoStock);
            ps.setInt(2, idProducto);
            ps.executeUpdate();
        }
    }

    /** Convierte una fila de ResultSet en objeto Producto. */
    private Producto mapear(ResultSet rs) throws SQLException {
        return new Producto(
                rs.getInt("id_producto"),
                rs.getString("nombre"),
                rs.getString("unidad"),
                rs.getBigDecimal("stock_actual"),
                rs.getBigDecimal("stock_minimo"),
                rs.getString("descripcion")
        );
    }
}
