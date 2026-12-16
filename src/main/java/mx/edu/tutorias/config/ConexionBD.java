package mx.edu.tutorias.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import mx.edu.tutorias.dao.DatosException;

/**
 * Punto único para obtener conexiones JDBC a la base de datos.
 * <p>
 * Cada operación abre su conexión con try-with-resources y la cierra al
 * terminar; para una aplicación de escritorio local esto es simple y seguro.
 */
public final class ConexionBD {

    /** Configuración activa: la de config.properties o, si se usa el MySQL incluido, la que asigna App al iniciarlo. */
    private static ConfigBD config = ConfigBD.cargar();

    private ConexionBD() {
    }

    /** Reemplaza la configuración activa (por ejemplo, después de editarla). */
    public static synchronized void configurar(ConfigBD nueva) {
        config = nueva;
    }

    public static synchronized ConfigBD getConfig() {
        return config;
    }

    /** Abre una nueva conexión con la configuración activa. */
    public static Connection obtener() {
        ConfigBD c = getConfig();
        try {
            return DriverManager.getConnection(c.getUrl(), c.getUsuario(), c.getContrasena());
        } catch (SQLException e) {
            throw new DatosException(mensajeConexion(e), e);
        }
    }

    /** Intenta conectar con una configuración dada; lanza excepción si falla. */
    public static void probar(ConfigBD c) {
        try (Connection cn = DriverManager.getConnection(c.getUrl(), c.getUsuario(), c.getContrasena())) {
            cn.isValid(3);
        } catch (SQLException e) {
            throw new DatosException(mensajeConexion(e), e);
        }
    }

    /** ¿El error indica que la base de datos todavía no se ha creado? */
    public static boolean faltaBaseDatos(DatosException e) {
        return e.getCause() instanceof SQLException sql && sql.getErrorCode() == 1049;
    }

    static String mensajeConexion(SQLException e) {
        int codigo = e.getErrorCode();
        // 1045: contraseña incorrecta; 1698: MySQL/MariaDB exige contraseña (o autenticación del sistema) para ese usuario
        if (codigo == 1045 || codigo == 1698) {
            return "Usuario o contraseña de MySQL incorrectos.";
        }
        if (codigo == 1044) {
            return "El usuario de MySQL no tiene permiso sobre esa base de datos.";
        }
        if (codigo == 1049) {
            return "La base de datos todavía no existe. Créela con el botón \"Crear base de datos\".";
        }
        if ("08S01".equals(e.getSQLState()) || "08001".equals(e.getSQLState())) {
            return "No se pudo conectar al servidor MySQL. Verifique que esté encendido "
                    + "y que el host y el puerto sean correctos.";
        }
        return "Error de conexión con la base de datos: " + e.getMessage();
    }
}
