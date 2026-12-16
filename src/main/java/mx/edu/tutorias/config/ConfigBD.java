package mx.edu.tutorias.config;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/**
 * Parámetros de conexión a MySQL.
 * <p>
 * Se leen del archivo {@code config.properties} ubicado junto al programa.
 * Si esa carpeta no permite escribir, se guarda en la carpeta del usuario
 * (ver {@link Rutas}). Si el archivo no existe, se usan valores por defecto
 * y se crea al guardar desde la ventana de configuración.
 */
public class ConfigBD {

    public static final String ARCHIVO = "config.properties";

    private String host = "localhost";
    private int puerto = 3306;
    private String baseDatos = "tutorias";
    private String usuario = "root";
    private String contrasena = "";
    /** true si el usuario eligió su propio servidor MySQL en lugar del incluido. */
    private boolean externo;

    public ConfigBD() {
    }

    public ConfigBD(String host, int puerto, String baseDatos, String usuario, String contrasena) {
        this.host = host;
        this.puerto = puerto;
        this.baseDatos = baseDatos;
        this.usuario = usuario;
        this.contrasena = contrasena;
    }

    /** Ruta donde se guarda la configuración. */
    public static Path rutaArchivo() {
        return Rutas.carpetaDatos().resolve(ARCHIVO);
    }

    /**
     * Carga la configuración. Primero busca la guardada por el usuario; si no existe,
     * la que viene junto al programa; si tampoco, regresa los valores por defecto.
     */
    public static ConfigBD cargar() {
        ConfigBD config = new ConfigBD();
        Path ruta = rutaArchivo();
        if (!Files.exists(ruta)) {
            ruta = Rutas.carpetaPrograma().resolve(ARCHIVO);
        }
        if (!Files.exists(ruta)) {
            return config;
        }
        Properties p = new Properties();
        try (InputStream in = Files.newInputStream(ruta)) {
            p.load(in);
        } catch (IOException e) {
            return config;
        }
        config.host = p.getProperty("db.host", config.host).trim();
        config.baseDatos = p.getProperty("db.nombre", config.baseDatos).trim();
        config.usuario = p.getProperty("db.usuario", config.usuario).trim();
        config.contrasena = p.getProperty("db.contrasena", config.contrasena);
        config.externo = "externo".equalsIgnoreCase(p.getProperty("db.modo", "").trim());
        try {
            config.puerto = Integer.parseInt(p.getProperty("db.puerto", "3306").trim());
        } catch (NumberFormatException e) {
            config.puerto = 3306;
        }
        return config;
    }

    /** Guarda la configuración en {@code config.properties}. */
    public void guardar() throws IOException {
        Properties p = new Properties();
        p.setProperty("db.host", host);
        p.setProperty("db.puerto", String.valueOf(puerto));
        p.setProperty("db.nombre", baseDatos);
        p.setProperty("db.usuario", usuario);
        p.setProperty("db.contrasena", contrasena);
        p.setProperty("db.modo", externo ? "externo" : "incluido");
        try (OutputStream out = Files.newOutputStream(rutaArchivo())) {
            p.store(out, "Conexion a MySQL - Sistema de Tutorias");
        }
    }

    /** URL JDBC construida a partir de los parámetros. */
    public String getUrl() {
        return "jdbc:mysql://" + host + ":" + puerto + "/" + baseDatos
                + "?useSSL=false"
                + "&allowPublicKeyRetrieval=true"
                + zonaHoraria()
                + "&characterEncoding=UTF-8"
                + "&connectTimeout=5000";
    }

    /**
     * Fechas y horas siempre en la hora de esta computadora, sin importar la zona del servidor.
     * <p>
     * Se le indica a MySQL la diferencia horaria local (por ejemplo, -06:00) para la sesión.
     * Se usa la diferencia numérica, no el nombre de la zona, porque en Windows MySQL nombra su
     * zona como "Central Standard Time (Mexico)" (que el conector no reconoce) y no siempre
     * tiene cargadas las tablas de zonas horarias.
     */
    static String zonaHoraria() {
        String desfase = java.time.ZonedDateTime.now().getOffset().getId();
        if ("Z".equals(desfase)) {
            desfase = "+00:00";
        }
        return "&connectionTimeZone=LOCAL&sessionVariables="
                + java.net.URLEncoder.encode("time_zone='" + desfase + "'", java.nio.charset.StandardCharsets.UTF_8);
    }

    public String getHost() { return host; }
    public void setHost(String host) { this.host = host; }
    public int getPuerto() { return puerto; }
    public void setPuerto(int puerto) { this.puerto = puerto; }
    public String getBaseDatos() { return baseDatos; }
    public void setBaseDatos(String baseDatos) { this.baseDatos = baseDatos; }
    public String getUsuario() { return usuario; }
    public void setUsuario(String usuario) { this.usuario = usuario; }
    public boolean isExterno() { return externo; }
    public void setExterno(boolean externo) { this.externo = externo; }
    public String getContrasena() { return contrasena; }
    public void setContrasena(String contrasena) { this.contrasena = contrasena; }
}
