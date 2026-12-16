package mx.edu.tutorias;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import mx.edu.tutorias.config.ConexionBD;
import mx.edu.tutorias.config.ConfigBD;
import mx.edu.tutorias.config.InstaladorBD;
import java.util.List;

/**
 * Prepara una base de datos de pruebas (tutorias_test) a partir de los
 * scripts reales del proyecto. Se configura con propiedades del sistema:
 * prueba.host, prueba.puerto, prueba.usuario, prueba.contrasena.
 */
final class BaseDatosPrueba {

    static final String NOMBRE = "tutorias_test";

    private BaseDatosPrueba() {
    }

    static ConfigBD config() {
        return new ConfigBD(
                System.getProperty("prueba.host", "127.0.0.1"),
                Integer.parseInt(System.getProperty("prueba.puerto", "3306")),
                NOMBRE,
                System.getProperty("prueba.usuario", "root"),
                System.getProperty("prueba.contrasena", ""));
    }

    /** ¿Hay un servidor MySQL disponible para las pruebas de integración? */
    static boolean disponible() {
        ConfigBD c = config();
        String url = "jdbc:mysql://" + c.getHost() + ":" + c.getPuerto() + "/?useSSL=false&allowPublicKeyRetrieval=true";
        try (Connection cn = DriverManager.getConnection(url, c.getUsuario(), c.getContrasena())) {
            return cn.isValid(2);
        } catch (SQLException e) {
            return false;
        }
    }

    /** Borra y vuelve a crear la base de pruebas con el esquema y los datos de ejemplo. */
    static void recrear() throws IOException, SQLException {
        ConfigBD c = config();
        String url = "jdbc:mysql://" + c.getHost() + ":" + c.getPuerto()
                + "/?useSSL=false&allowPublicKeyRetrieval=true";
        try (Connection cn = DriverManager.getConnection(url, c.getUsuario(), c.getContrasena());
             Statement st = cn.createStatement()) {
            for (String archivo : new String[] {"database/tutorias.sql", "database/datos_prueba.sql"}) {
                for (String sentencia : sentencias(Path.of(archivo))) {
                    st.execute(sentencia);
                }
            }
        }
        ConexionBD.configurar(c);
    }

    private static List<String> sentencias(Path archivo) throws IOException {
        return InstaladorBD.sentencias(Files.readString(archivo, StandardCharsets.UTF_8), NOMBRE);
    }
}
