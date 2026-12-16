package mx.edu.tutorias.config;

import java.io.IOException;
import java.io.RandomAccessFile;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Stream;

/**
 * MySQL incluido con el programa (carpeta {@code mysql\} junto al .exe).
 * <p>
 * Permite usar el sistema sin instalar MySQL: al abrir el programa se enciende
 * un servidor MySQL privado (solo accesible desde esta computadora), la primera
 * vez se crea la base de datos y, al cerrar el programa, el servidor se apaga.
 * Los datos se guardan en la carpeta {@code datos\}, junto a {@code mysql\}.
 * <p>
 * Si el usuario configura otro servidor MySQL desde la ventana de conexión,
 * el MySQL incluido deja de usarse.
 */
public final class ServidorIntegrado {

    /** Puerto preferido; distinto de 3306 para no chocar con otro MySQL instalado. */
    public static final int PUERTO_PREFERIDO = 3399;
    private static final Logger LOG = Logger.getLogger(ServidorIntegrado.class.getName());

    private static Process proceso;
    private static int puerto;
    private static FileLock candado;

    private ServidorIntegrado() {
    }

    /** Se lanza cuando el programa ya está abierto en esta computadora. */
    public static class YaAbiertoException extends Exception {
        YaAbiertoException() {
            super("El Sistema de Tutorías ya está abierto en esta computadora.");
        }
    }

    // ------------------------------------------------------------------ ubicación

    /**
     * Busca la carpeta {@code mysql} junto al programa o, si se ejecuta desde
     * {@code codigo-fuente} (NetBeans), en la carpeta de arriba.
     */
    public static Optional<Path> localizar() {
        if (!System.getProperty("os.name", "").toLowerCase().startsWith("windows")) {
            return Optional.empty();
        }
        Path programa = Rutas.carpetaPrograma();
        List<Path> candidatas = new ArrayList<>();
        candidatas.add(programa.resolve("mysql"));
        if (programa.getParent() != null) {
            candidatas.add(programa.getParent().resolve("mysql"));
        }
        return candidatas.stream()
                .filter(m -> Files.isRegularFile(m.resolve("bin").resolve("mysqld.exe")))
                .findFirst();
    }

    /** ¿Se debe usar el MySQL incluido? (existe y el usuario no eligió otro servidor) */
    public static boolean debeUsarse() {
        return localizar().isPresent() && !ConfigBD.cargar().isExterno();
    }

    /** Carpeta de datos: junto a {@code mysql\}, o en la carpeta del usuario si ahí no se puede escribir. */
    static Path carpetaBase(Path mysql) {
        Path junto = mysql.toAbsolutePath().getParent();
        return Rutas.sePuedeEscribir(junto) ? junto : Rutas.carpetaUsuario();
    }

    // ------------------------------------------------------------------ inicio

    /**
     * Enciende el MySQL incluido y deja lista la base de datos.
     *
     * @param avance recibe mensajes para mostrar al usuario mientras espera
     * @return la configuración de conexión al servidor encendido
     */
    public static synchronized ConfigBD iniciar(Consumer<String> avance) throws YaAbiertoException, IOException {
        Path mysql = localizar().orElseThrow(() -> new IOException("No se encontró la carpeta mysql."));
        Path base = carpetaBase(mysql);
        Path datos = base.resolve("datos");
        Files.createDirectories(base);
        tomarCandado(base);

        if (!Files.isDirectory(datos.resolve("mysql"))) {
            avance.accept("Preparando la base de datos por primera vez…");
            inicializar(mysql, base, datos);
        }

        avance.accept("Iniciando la base de datos…");
        puerto = elegirPuerto(datos);
        if (!responde(puerto)) {
            encender(mysql, datos, puerto);
        }

        ConfigBD config = new ConfigBD("127.0.0.1", puerto, "tutorias", "root", "");
        if (!existeBase(config)) {
            avance.accept("Creando la base de datos del sistema…");
            InstaladorBD.crear(config, true);
        }
        Runtime.getRuntime().addShutdownHook(new Thread(ServidorIntegrado::detener, "apagar-mysql"));
        return config;
    }

    /** Evita abrir el programa dos veces sobre los mismos datos. */
    private static void tomarCandado(Path base) throws IOException, YaAbiertoException {
        if (candado != null) {
            return;
        }
        FileChannel canal = new RandomAccessFile(base.resolve(".sistema-abierto").toFile(), "rw").getChannel();
        FileLock lock = canal.tryLock();
        if (lock == null) {
            canal.close();
            throw new YaAbiertoException();
        }
        candado = lock;
    }

    /** Crea los archivos iniciales de MySQL en una carpeta temporal y luego la renombra a "datos". */
    private static void inicializar(Path mysql, Path base, Path datos) throws IOException {
        Path temporal = base.resolve("datos-preparando");
        borrarCarpeta(temporal);
        if (Files.exists(datos)) {
            // Nunca se borra información: una carpeta "datos" incompleta se aparta con otro nombre.
            boolean vacia;
            try (Stream<Path> s = Files.list(datos)) {
                vacia = s.findAny().isEmpty();
            }
            if (vacia) {
                Files.delete(datos);
            } else {
                String sello = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss"));
                Files.move(datos, base.resolve("datos-incompletos-" + sello));
            }
        }
        Path bitacora = base.resolve("mysql-preparacion.log");
        List<String> cmd = List.of(
                mysql.resolve("bin").resolve("mysqld.exe").toString(),
                "--no-defaults",
                "--basedir=" + mysql.toAbsolutePath(),
                "--datadir=" + temporal.toAbsolutePath(),
                "--initialize-insecure",
                "--log-error=" + bitacora.toAbsolutePath());
        Process p = new ProcessBuilder(cmd)
                .redirectOutput(ProcessBuilder.Redirect.DISCARD)
                .redirectError(ProcessBuilder.Redirect.DISCARD)
                .start();
        try {
            if (!p.waitFor(5, TimeUnit.MINUTES)) {
                p.destroyForcibly();
                throw new IOException("MySQL tardó demasiado en prepararse.");
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            p.destroyForcibly();
            throw new IOException("Se interrumpió la preparación de MySQL.", e);
        }
        if (p.exitValue() != 0 || !Files.isDirectory(temporal.resolve("mysql"))) {
            throw new IOException("No se pudo preparar MySQL. " + ultimasLineas(bitacora));
        }
        Files.move(temporal, datos, StandardCopyOption.ATOMIC_MOVE);
    }

    /**
     * Usa el puerto preferido si está libre. Si está ocupado por un MySQL incluido que
     * quedó encendido (por ejemplo, tras un apagón) y usa estos mismos datos, se reutiliza;
     * si lo ocupa otro programa, se busca un puerto libre.
     */
    private static int elegirPuerto(Path datos) throws IOException {
        if (puertoLibre(PUERTO_PREFERIDO) || esNuestro(PUERTO_PREFERIDO, datos)) {
            return PUERTO_PREFERIDO;
        }
        try (ServerSocket s = new ServerSocket(0, 1, InetAddress.getLoopbackAddress())) {
            return s.getLocalPort();
        }
    }

    private static boolean puertoLibre(int p) {
        try (ServerSocket s = new ServerSocket(p, 1, InetAddress.getLoopbackAddress())) {
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    private static boolean esNuestro(int p, Path datos) {
        try (Connection cn = conectar(p); Statement st = cn.createStatement();
             ResultSet rs = st.executeQuery("SELECT @@datadir")) {
            return rs.next() && normalizar(Path.of(rs.getString(1))).equals(normalizar(datos));
        } catch (SQLException | RuntimeException e) {
            return false;
        }
    }

    private static String normalizar(Path p) {
        String s = p.toAbsolutePath().normalize().toString().toLowerCase();
        return s.endsWith("\\") || s.endsWith("/") ? s.substring(0, s.length() - 1) : s;
    }

    private static void encender(Path mysql, Path datos, int p) throws IOException {
        List<String> cmd = new ArrayList<>(List.of(
                mysql.resolve("bin").resolve("mysqld.exe").toString(),
                "--no-defaults",
                "--basedir=" + mysql.toAbsolutePath(),
                "--datadir=" + datos.toAbsolutePath(),
                "--port=" + p,
                "--bind-address=127.0.0.1",       // solo accesible desde esta computadora
                "--mysqlx=OFF",
                "--disable-log-bin",              // no se necesita replicación
                "--innodb-buffer-pool-size=64M",  // memoria moderada para equipos escolares
                "--character-set-server=utf8mb4",
                "--log-error=" + datos.resolve("error.log").toAbsolutePath()));
        proceso = new ProcessBuilder(cmd)
                .redirectOutput(ProcessBuilder.Redirect.DISCARD)
                .redirectError(ProcessBuilder.Redirect.DISCARD)
                .start();
        long limite = System.currentTimeMillis() + 120_000;
        while (System.currentTimeMillis() < limite) {
            if (responde(p)) {
                return;
            }
            if (!proceso.isAlive()) {
                throw new IOException("MySQL se detuvo al iniciar. " + ultimasLineas(datos.resolve("error.log")));
            }
            try {
                Thread.sleep(500);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new IOException("Se interrumpió el inicio de MySQL.", e);
            }
        }
        throw new IOException("MySQL tardó demasiado en iniciar. " + ultimasLineas(datos.resolve("error.log")));
    }

    private static boolean responde(int p) {
        try (Connection cn = conectar(p)) {
            return cn.isValid(2);
        } catch (SQLException e) {
            return false;
        }
    }

    private static Connection conectar(int p) throws SQLException {
        return DriverManager.getConnection("jdbc:mysql://127.0.0.1:" + p
                + "/?useSSL=false&allowPublicKeyRetrieval=true&connectTimeout=2000", "root", "");
    }

    private static boolean existeBase(ConfigBD c) throws IOException {
        try (Connection cn = conectar(c.getPuerto()); Statement st = cn.createStatement();
             ResultSet rs = st.executeQuery("SELECT 1 FROM INFORMATION_SCHEMA.SCHEMATA WHERE SCHEMA_NAME = 'tutorias'")) {
            return rs.next();
        } catch (SQLException e) {
            throw new IOException("No se pudo consultar MySQL: " + e.getMessage(), e);
        }
    }

    // ------------------------------------------------------------------ apagado

    /** Apaga el MySQL incluido de forma ordenada (se llama al cerrar el programa). */
    public static synchronized void detener() {
        if (puerto == 0) {
            return;
        }
        try (Connection cn = conectar(puerto); Statement st = cn.createStatement()) {
            st.execute("SHUTDOWN");
        } catch (SQLException e) {
            LOG.log(Level.FINE, "MySQL ya estaba apagado", e);
        }
        if (proceso != null) {
            try {
                if (!proceso.waitFor(30, TimeUnit.SECONDS)) {
                    proceso.destroy();
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        puerto = 0;
    }

    // ------------------------------------------------------------------ utilidades

    private static String ultimasLineas(Path archivo) {
        try {
            List<String> lineas = Files.readAllLines(archivo, StandardCharsets.UTF_8);
            return "Detalle: " + String.join(" | ", lineas.subList(Math.max(0, lineas.size() - 3), lineas.size()));
        } catch (IOException | RuntimeException e) {
            return "";
        }
    }

    private static void borrarCarpeta(Path carpeta) throws IOException {
        if (!Files.exists(carpeta)) {
            return;
        }
        try (Stream<Path> s = Files.walk(carpeta)) {
            for (Path p : s.sorted(Comparator.reverseOrder()).toList()) {
                Files.delete(p);
            }
        }
    }
}
