package com.dela.inventario.modelo;

import java.math.BigDecimal;

/** POJO: representa un producto del inventario (tabla productos). */
public class Producto {

    private int idProducto;
    private String nombre;
    private String unidad;           // Litros, Kg, Unidades...
    private BigDecimal stockActual;  // cantidad actual en almacén
    private BigDecimal stockMinimo;  // umbral para alertas
    private String descripcion;

    /** Constructor vacío: convención JavaBean / JDBC. */
    public Producto() {
    }

    /** Constructor completo: crear objeto con todos los datos. */
    public Producto(int idProducto, String nombre, String unidad,
                    BigDecimal stockActual, BigDecimal stockMinimo, String descripcion) {
        this.idProducto = idProducto;
        this.nombre = nombre;
        this.unidad = unidad;
        this.stockActual = stockActual;
        this.stockMinimo = stockMinimo;
        this.descripcion = descripcion;
    }

    // --- getters y setters ---

    public int getIdProducto() {
        return idProducto;
    }

    public void setIdProducto(int idProducto) {
        this.idProducto = idProducto;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getUnidad() {
        return unidad;
    }

    public void setUnidad(String unidad) {
        this.unidad = unidad;
    }

    public BigDecimal getStockActual() {
        return stockActual;
    }

    public void setStockActual(BigDecimal stockActual) {
        this.stockActual = stockActual;
    }

    public BigDecimal getStockMinimo() {
        return stockMinimo;
    }

    public void setStockMinimo(BigDecimal stockMinimo) {
        this.stockMinimo = stockMinimo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    /** Regla de negocio: true si el stock está por debajo del mínimo. */
    public boolean estaBajoMinimo() {
        return stockActual.compareTo(stockMinimo) < 0;
    }
}
