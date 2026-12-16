package mx.edu.tutorias.config;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Carpetas donde el programa guarda su configuración y su bitácora.
 * <p>
 * Lo normal es usar la carpeta del programa (junto al .exe). Si Windows no
 * permite escribir ahí (por ejemplo, en "Archivos de programa"), se usa la
 * carpeta del usuario: {@code %APPDATA%\SistemaTutorias}.
 */
public final class Rutas {

    private static Path carpetaDatos;

    private Rutas() {
    }

    /** Carpeta desde donde se ejecuta el programa. */
    public static Path carpetaPrograma() {
        return Paths.get(System.getProperty("user.dir")).toAbsolutePath();
    }

    /** Carpeta personal del usuario para el programa. */
    public static Path carpetaUsuario() {
        String appData = System.getenv("APPDATA");
        if (appData != null && !appData.isBlank()) {
            return Paths.get(appData, "SistemaTutorias");
        }
        return Paths.get(System.getProperty("user.home"), ".sistema-tutorias");
    }

    /** Carpeta donde se puede escribir: la del programa o, si no se permite, la del usuario. */
    public static synchronized Path carpetaDatos() {
        if (carpetaDatos == null) {
            carpetaDatos = sePuedeEscribir(carpetaPrograma()) ? carpetaPrograma() : carpetaUsuario();
            try {
                Files.createDirectories(carpetaDatos);
            } catch (IOException e) {
                // Si tampoco se puede crear, el error se informará al intentar guardar.
            }
        }
        return carpetaDatos;
    }

    /** Prueba real de escritura (en Windows, "isWritable" no siempre es confiable). */
    static boolean sePuedeEscribir(Path carpeta) {
        try {
            Path prueba = Files.createTempFile(carpeta, ".prueba", ".tmp");
            Files.delete(prueba);
            return true;
        } catch (IOException | SecurityException | UnsupportedOperationException e) {
            return false;
        }
    }
}
