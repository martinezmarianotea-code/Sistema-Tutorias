package mx.edu.tutorias;

import java.io.IOException;
import java.util.Locale;
import java.util.logging.FileHandler;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;
import javax.swing.SwingUtilities;
import mx.edu.tutorias.config.Rutas;
import mx.edu.tutorias.config.ServidorIntegrado;
import mx.edu.tutorias.vista.PantallaInicio;
import mx.edu.tutorias.vista.LoginFrame;
import mx.edu.tutorias.vista.componentes.Mensajes;
import mx.edu.tutorias.vista.componentes.Tema;

/**
 * Punto de entrada del Sistema de Gestión y Control de Tutorías.
 * Escuela Secundaria General Salina Cruz No. 3.
 */
public final class App {

    private static final Logger LOG = Logger.getLogger(App.class.getName());

    private App() {
    }

    public static void main(String[] args) {
        Locale.setDefault(Locale.forLanguageTag("es-MX"));
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("sun.java2d.uiScale.enabled", "true");
        configurarBitacora();

        Thread.setDefaultUncaughtExceptionHandler((hilo, error) -> {
            LOG.log(Level.SEVERE, "Error no controlado", error);
            SwingUtilities.invokeLater(() -> Mensajes.error(null,
                    "Ocurrió un error inesperado. Detalle registrado en tutorias.log\n" + error));
        });

        SwingUtilities.invokeLater(() -> {
            Tema.aplicar();
            if (ServidorIntegrado.debeUsarse()) {
                // Paquete con MySQL incluido: se enciende antes de pedir usuario y contraseña.
                new PantallaInicio().iniciar();
            } else {
                new LoginFrame().setVisible(true);
            }
        });
    }

    /** Registra advertencias y errores en tutorias.log (junto a la configuración) para soporte. */
    private static void configurarBitacora() {
        try {
            String ruta = Rutas.carpetaDatos().resolve("tutorias.log").toString();
            FileHandler archivo = new FileHandler(ruta, 1_000_000, 1, true);
            archivo.setFormatter(new SimpleFormatter());
            archivo.setLevel(Level.WARNING);
            archivo.setEncoding("UTF-8");
            Logger.getLogger("mx.edu.tutorias").addHandler(archivo);
        } catch (IOException | SecurityException e) {
            LOG.log(Level.INFO, "No se pudo crear tutorias.log", e);
        }
    }
}
