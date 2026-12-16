package mx.edu.tutorias.config;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import mx.edu.tutorias.dao.DatosException;

/**
 * Crea la base de datos desde el propio programa, con los scripts SQL que
 * vienen incluidos en el ejecutable (database/tutorias.sql y datos_prueba.sql).
 * Así no es necesario usar MySQL Workbench ni la consola para instalar.
 */
public final class InstaladorBD {

    private static final String NOMBRE_EN_SCRIPT = "tutorias";

    private InstaladorBD() {
    }

    /**
     * Crea la base de datos indicada en la configuración.
     * Por seguridad, se niega si la base de datos ya existe (nunca borra información).
     */
    public static void crear(ConfigBD c, boolean conDatosDePrueba) {
        String nombre = c.getBaseDatos();
        if (!nombre.matches("[A-Za-z0-9_]{1,64}")) {
            throw new DatosException("El nombre de la base de datos solo puede tener letras, números y guion bajo.", null);
        }
        String url = "jdbc:mysql://" + c.getHost() + ":" + c.getPuerto()
                + "/?useSSL=false&allowPublicKeyRetrieval=true&connectTimeout=5000" + ConfigBD.zonaHoraria();
        try (Connection cn = DriverManager.getConnection(url, c.getUsuario(), c.getContrasena())) {
            if (existe(cn, nombre)) {
                throw new DatosException("La base de datos \"" + nombre + "\" ya existe. No se modificó nada.", null);
            }
            try (Statement st = cn.createStatement()) {
                ejecutar(st, "/sql/tutorias.sql", nombre);
                if (conDatosDePrueba) {
                    ejecutar(st, "/sql/datos_prueba.sql", nombre);
                }
            } catch (SQLException | IOException e) {
                // La base no existía antes: se elimina lo creado a medias para poder reintentar.
                try (Statement st = cn.createStatement()) {
                    st.execute("DROP DATABASE IF EXISTS `" + nombre + "`");
                } catch (SQLException ignorado) {
                    // Se informa el error original.
                }
                throw new DatosException("No se pudo crear la base de datos: " + e.getMessage(), e);
            }
        } catch (SQLException e) {
            throw new DatosException(ConexionBD.mensajeConexion(e), e);
        }
    }

    private static boolean existe(Connection cn, String nombre) throws SQLException {
        try (PreparedStatement ps = cn.prepareStatement(
                "SELECT 1 FROM INFORMATION_SCHEMA.SCHEMATA WHERE SCHEMA_NAME = ?")) {
            ps.setString(1, nombre);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private static void ejecutar(Statement st, String recurso, String nombre) throws IOException, SQLException {
        try (InputStream in = InstaladorBD.class.getResourceAsStream(recurso)) {
            if (in == null) {
                throw new IOException("No se encontró el script " + recurso + " dentro del programa.");
            }
            String texto = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            for (String sentencia : sentencias(texto, nombre)) {
                st.execute(sentencia);
            }
        }
    }

    /**
     * Divide un script SQL en sentencias: quita comentarios "--", separa por ';'
     * al final de línea y cambia el nombre de la base de datos si es distinto.
     */
    public static List<String> sentencias(String script, String nombreBase) {
        StringBuilder sb = new StringBuilder();
        for (String linea : script.split("\\r?\\n")) {
            String t = linea.strip();
            if (t.isEmpty() || t.startsWith("--")) {
                continue;
            }
            sb.append(quitarComentarioFinal(linea)).append('\n');
        }
        String texto = sb.toString();
        if (!NOMBRE_EN_SCRIPT.equals(nombreBase)) {
            texto = texto.replaceAll("\\b" + NOMBRE_EN_SCRIPT + "\\b", nombreBase);
        }
        List<String> lista = new ArrayList<>();
        for (String s : texto.split(";\\s*\\n")) {
            if (!s.isBlank()) {
                lista.add(s.strip());
            }
        }
        return lista;
    }

    /** Quita un comentario "--" al final de la línea, respetando el texto entre comillas. */
    private static String quitarComentarioFinal(String linea) {
        boolean enCadena = false;
        for (int i = 0; i < linea.length() - 1; i++) {
            char ch = linea.charAt(i);
            if (ch == '\'') {
                enCadena = !enCadena;
            } else if (!enCadena && ch == '-' && linea.charAt(i + 1) == '-') {
                return linea.substring(0, i);
            }
        }
        return linea;
    }
}
