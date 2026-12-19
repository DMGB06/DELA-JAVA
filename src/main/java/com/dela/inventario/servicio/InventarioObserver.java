package com.dela.inventario.servicio;

/**
 * Patrón Observer: pantallas que implementen esto se actualizan solas
 * cuando cambia el inventario (ingreso, salida, CRUD producto).
 */
public interface InventarioObserver {
    void onInventarioActualizado();
}
