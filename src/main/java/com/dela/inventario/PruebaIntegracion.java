package com.dela.inventario;

import com.dela.inventario.dao.UsuarioDAO;
import com.dela.inventario.modelo.Producto;
import com.dela.inventario.modelo.Usuario;
import com.dela.inventario.servicio.InventarioService;
import com.dela.inventario.util.ConexionBD;
import com.dela.inventario.vista.*;

import javax.swing.*;
import java.math.BigDecimal;
import java.sql.Connection;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Prueba integral del sistema (BD + lógica + vistas Swing).
 * Ejecutar: java -cp target/classes;lib/* com.dela.inventario.PruebaIntegracion
 */
public class PruebaIntegracion {

    private static final AtomicInteger OK = new AtomicInteger();   // pruebas exitosas
    private static final AtomicInteger FAIL = new AtomicInteger(); // pruebas fallidas

    /** Lambda de prueba que puede lanzar excepciones. */
    @FunctionalInterface
    private interface PruebaFn {
        void run() throws Exception;
    }

    public static void main(String[] args) throws Exception {
        System.out.println("=== PRUEBA INTEGRAL DELA INVENTARIO ===\n");

        probar("Conexión MySQL", PruebaIntegracion::probarConexion);
        probar("Login correcto (admin)", PruebaIntegracion::probarLoginOk);
        probar("Login incorrecto", PruebaIntegracion::probarLoginFail);
        probar("Listar productos", PruebaIntegracion::probarListarProductos);
        probar("Registrar producto", PruebaIntegracion::probarRegistrarProducto);
        probar("Actualizar producto", PruebaIntegracion::probarActualizarProducto);
        probar("Registrar ingreso", PruebaIntegracion::probarIngreso);
        probar("Registrar salida", PruebaIntegracion::probarSalida);
        probar("Consultar stock", PruebaIntegracion::probarStock);
        probar("Alertas stock bajo", PruebaIntegracion::probarAlertas);
        probar("Salida con stock insuficiente", PruebaIntegracion::probarSalidaInsuficiente);
        probar("Eliminar producto", PruebaIntegracion::probarEliminarProducto);
        probar("Interfaz Swing (paneles)", PruebaIntegracion::probarInterfazSwing);

        System.out.println("\n=== RESUMEN ===");
        System.out.println("OK:   " + OK.get());
        System.out.println("FAIL: " + FAIL.get());

        if (FAIL.get() > 0) {
            System.exit(1);
        }
        System.out.println("\nTODAS LAS PRUEBAS PASARON.");
    }

    /** Ejecuta una prueba y cuenta OK o FAIL. */
    private static void probar(String nombre, PruebaFn prueba) {
        System.out.print("[" + nombre + "] ... ");
        try {
            prueba.run();
            OK.incrementAndGet();
            System.out.println("OK");
        } catch (Exception | AssertionError e) {
            FAIL.incrementAndGet();
            System.out.println("FALLÓ");
            System.out.println("   -> " + e.getMessage());
        }
    }

    // --- pruebas de BD y login ---

    private static void probarConexion() throws Exception {
        try (Connection c = ConexionBD.getInstancia().getConnection()) {
            assertTrue(c != null && c.isValid(3), "Conexión no válida");
        }
    }

    private static void probarLoginOk() throws Exception {
        Optional<Usuario> u = new UsuarioDAO().autenticar("admin", "admin123");
        assertTrue(u.isPresent(), "Debería autenticar admin");
        assertTrue("Administrador DELA".equals(u.get().getNombreCompleto()), "Nombre incorrecto");
    }

    private static void probarLoginFail() throws Exception {
        Optional<Usuario> u = new UsuarioDAO().autenticar("admin", "mal");
        assertTrue(u.isEmpty(), "No debería autenticar contraseña incorrecta");
    }

    private static void probarListarProductos() throws Exception {
        List<Producto> lista = new InventarioService().listarProductos();
        assertTrue(lista.size() >= 3, "Se esperaban al menos 3 productos semilla, hay " + lista.size());
    }

    private static int idProductoPrueba; // ID del producto creado en pruebas CRUD

    // --- pruebas CRUD y movimientos ---

    private static void probarRegistrarProducto() throws Exception {
        InventarioService svc = new InventarioService();
        Producto p = new Producto(0, "Producto QA Test", "Und", new BigDecimal("100"), new BigDecimal("10"), "Prueba auto");
        svc.registrarProducto(p);
        Producto creado = svc.listarProductos().stream()
                .filter(x -> "Producto QA Test".equals(x.getNombre()))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Producto QA no encontrado tras insertar"));
        idProductoPrueba = creado.getIdProducto();
        assertTrue(idProductoPrueba > 0, "ID inválido");
    }

    private static void probarActualizarProducto() throws Exception {
        InventarioService svc = new InventarioService();
        Producto p = svc.listarProductos().stream()
                .filter(x -> x.getIdProducto() == idProductoPrueba)
                .findFirst()
                .orElseThrow(() -> new AssertionError("Producto QA no existe"));
        p.setDescripcion("Actualizado por prueba");
        p.setStockMinimo(new BigDecimal("20"));
        svc.actualizarProducto(p);
        Producto actualizado = svc.listarProductos().stream()
                .filter(x -> x.getIdProducto() == idProductoPrueba)
                .findFirst()
                .orElseThrow();
        assertTrue("Actualizado por prueba".equals(actualizado.getDescripcion()), "Descripción no actualizada");
    }

    private static void probarIngreso() throws Exception {
        InventarioService svc = new InventarioService();
        BigDecimal antes = obtenerStock(svc, idProductoPrueba);
        svc.registrarIngreso(idProductoPrueba, new BigDecimal("25"));
        BigDecimal despues = obtenerStock(svc, idProductoPrueba);
        assertTrue(despues.compareTo(antes.add(new BigDecimal("25"))) == 0,
                "Stock esperado " + antes.add(new BigDecimal("25")) + " pero es " + despues);
    }

    private static void probarSalida() throws Exception {
        InventarioService svc = new InventarioService();
        BigDecimal antes = obtenerStock(svc, idProductoPrueba);
        svc.registrarSalida(idProductoPrueba, new BigDecimal("10"));
        BigDecimal despues = obtenerStock(svc, idProductoPrueba);
        assertTrue(despues.compareTo(antes.subtract(new BigDecimal("10"))) == 0,
                "Stock esperado " + antes.subtract(new BigDecimal("10")) + " pero es " + despues);
    }

    private static void probarStock() throws Exception {
        InventarioService svc = new InventarioService();
        List<String[]> filas = svc.filasParaTablaStock();
        assertTrue(filas.size() >= 4, "Tabla stock debería tener al menos 4 filas");
        BigDecimal total = svc.calcularTotalUnidades();
        assertTrue(total.compareTo(BigDecimal.ZERO) > 0, "Total unidades debe ser > 0");
    }

    private static void probarAlertas() throws Exception {
        InventarioService svc = new InventarioService();
        List<Producto> alertas = svc.obtenerAlertasStockBajo();
        assertTrue(!alertas.isEmpty(), "Debería haber alertas (Yogurt semilla está bajo mínimo)");
        boolean yogurt = alertas.stream().anyMatch(p -> p.getNombre().toLowerCase().contains("yogurt"));
        assertTrue(yogurt, "Yogurt natural debería aparecer en alertas");
    }

    private static void probarSalidaInsuficiente() throws Exception {
        InventarioService svc = new InventarioService();
        try {
            svc.registrarSalida(idProductoPrueba, new BigDecimal("999999"));
            throw new AssertionError("Debería lanzar excepción por stock insuficiente");
        } catch (IllegalStateException ex) {
            assertTrue(ex.getMessage().toLowerCase().contains("insuficiente"), ex.getMessage());
        }
    }

    private static void probarEliminarProducto() throws Exception {
        InventarioService svc = new InventarioService();
        svc.eliminarProducto(idProductoPrueba);
        boolean existe = svc.listarProductos().stream()
                .anyMatch(p -> p.getIdProducto() == idProductoPrueba);
        assertTrue(!existe, "Producto QA debería haberse eliminado");
    }

    /** Recorre todas las pantallas Swing en el EDT. */
    private static void probarInterfazSwing() throws Exception {
        CountDownLatch latch = new CountDownLatch(1); // espera a que termine el hilo Swing
        AtomicInteger errores = new AtomicInteger();

        SwingUtilities.invokeAndWait(() -> {
            try {
                DelaUi.aplicarTema();

                new LoginView().dispose();

                InventarioService svc = new InventarioService();
                Usuario admin = new Usuario(1, "admin", "admin123", "Administrador DELA");
                AppPrincipalFrame app = new AppPrincipalFrame(admin, svc);

                app.mostrarSeccion(AppPrincipalFrame.CARD_WELCOME);
                app.mostrarSeccion(AppPrincipalFrame.CARD_PRODUCTOS);
                app.mostrarSeccion(AppPrincipalFrame.CARD_INGRESO);
                app.mostrarSeccion(AppPrincipalFrame.CARD_SALIDA);
                app.mostrarSeccion(AppPrincipalFrame.CARD_STOCK);
                app.mostrarSeccion(AppPrincipalFrame.CARD_ALERTAS);

                assertTrue(app.getBtnProductos() != null, "Botón productos nulo");
                assertTrue(app.isShowing() || app.getWidth() > 0, "Frame no inicializado");

                app.dispose();
            } catch (Exception | AssertionError e) {
                errores.incrementAndGet();
                throw new RuntimeException(e);
            } finally {
                latch.countDown();
            }
        });

        if (!latch.await(30, TimeUnit.SECONDS)) {
            throw new AssertionError("Timeout esperando prueba Swing");
        }
        if (errores.get() > 0) {
            throw new AssertionError("Error en prueba Swing");
        }
    }

    /** Busca el stock actual de un producto por ID. */
    private static BigDecimal obtenerStock(InventarioService svc, int id) throws Exception {
        return svc.listarProductos().stream()
                .filter(p -> p.getIdProducto() == id)
                .findFirst()
                .orElseThrow(() -> new AssertionError("Producto no encontrado"))
                .getStockActual();
    }

    /** Mini assert: lanza AssertionError si la condición es falsa. */
    private static void assertTrue(boolean cond, String msg) {
        if (!cond) {
            throw new AssertionError(msg);
        }
    }
}
