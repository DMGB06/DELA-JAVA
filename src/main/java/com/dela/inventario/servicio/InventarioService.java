package com.dela.inventario.servicio;

import com.dela.inventario.dao.ProductoDAO;
import com.dela.inventario.modelo.Producto;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/** Lógica de negocio del inventario. Los controladores hablan con esta clase. */
public class InventarioService {

    private final ProductoDAO productoDAO = new ProductoDAO();
    private final List<InventarioObserver> observadores = new ArrayList<>();

    public void agregarObservador(InventarioObserver observador) {
        observadores.add(observador);
    }

    public void quitarObservador(InventarioObserver observador) {
        observadores.remove(observador);
    }

    /** Avisa a StockView y AlertasView que recarguen sus tablas. */
    private void notificarCambios() {
        for (InventarioObserver observador : observadores) {
            observador.onInventarioActualizado();
        }
    }

    public List<Producto> listarProductos() throws SQLException {
        return productoDAO.listarTodos();
    }

    public void registrarProducto(Producto producto) throws SQLException {
        productoDAO.insertar(producto);
        notificarCambios();
    }

    public void actualizarProducto(Producto producto) throws SQLException {
        productoDAO.actualizar(producto);
        notificarCambios();
    }

    public void eliminarProducto(int idProducto) throws SQLException {
        productoDAO.eliminar(idProducto);
        notificarCambios();
    }

    /** Suma cantidad al stock del producto. */
    public void registrarIngreso(int idProducto, BigDecimal cantidad) throws SQLException {
        if (cantidad.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor a cero.");
        }
        Producto producto = obtenerProducto(idProducto);
        BigDecimal nuevoStock = producto.getStockActual().add(cantidad);
        productoDAO.actualizarStock(idProducto, nuevoStock);
        notificarCambios();
    }

    /** Resta cantidad; falla si no hay stock suficiente. */
    public void registrarSalida(int idProducto, BigDecimal cantidad) throws SQLException {
        if (cantidad.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor a cero.");
        }
        Producto producto = obtenerProducto(idProducto);
        if (producto.getStockActual().compareTo(cantidad) < 0) {
            throw new IllegalStateException("Stock insuficiente para la salida solicitada.");
        }
        BigDecimal nuevoStock = producto.getStockActual().subtract(cantidad);
        productoDAO.actualizarStock(idProducto, nuevoStock);
        notificarCambios();
    }

    /** FP: filter — productos con stock bajo el mínimo. */
    public List<Producto> obtenerAlertasStockBajo() throws SQLException {
        return listarProductos().stream()
                .filter(Producto::estaBajoMinimo)
                .collect(Collectors.toList());
    }

    /** FP: map — convierte productos en filas para JTable. */
    public List<String[]> filasParaTablaStock() throws SQLException {
        return listarProductos().stream()
                .map(p -> new String[]{
                        p.getNombre(),
                        p.getUnidad(),
                        p.getStockActual().toPlainString(),
                        p.getStockMinimo().toPlainString(),
                        p.getDescripcion() != null ? p.getDescripcion() : "",
                        String.valueOf(p.getIdProducto()) // columna oculta con el ID
                })
                .collect(Collectors.toList());
    }

    /** FP: reduce — suma total de unidades de todos los productos. */
    public BigDecimal calcularTotalUnidades() throws SQLException {
        return listarProductos().stream()
                .map(Producto::getStockActual)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private Producto obtenerProducto(int idProducto) throws SQLException {
        Optional<Producto> producto = productoDAO.buscarPorId(idProducto);
        if (producto.isEmpty()) {
            throw new IllegalArgumentException("Producto no encontrado.");
        }
        return producto.get();
    }
}
