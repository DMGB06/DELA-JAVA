import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;

/** Prueba rápida de conexión al MySQL remoto. */
public class TestConexion {
    public static void main(String[] args) throws Exception {
        String url = "jdbc:mysql://89.117.19.84:33067/mysql?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
        String user = "mysql";
        String pass = "JAVA12345";

        System.out.println("Conectando a " + url + " ...");
        try (Connection c = DriverManager.getConnection(url, user, pass)) {
            System.out.println("OK - conexion establecida");
            try (Statement st = c.createStatement();
                 ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM usuarios")) {
                if (rs.next()) {
                    System.out.println("Usuarios en BD: " + rs.getInt(1));
                }
            } catch (Exception e) {
                System.out.println("Conecto pero falta tabla usuarios: " + e.getMessage());
                System.out.println("Ejecuta anexos/anexo_a_script.sql en el servidor remoto.");
            }
        }
    }
}
