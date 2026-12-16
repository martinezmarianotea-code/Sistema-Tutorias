package mx.edu.tutorias;

import java.awt.Component;
import java.awt.Container;
import java.awt.Frame;
import java.awt.Graphics2D;
import java.awt.Window;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import javax.imageio.ImageIO;
import javax.swing.AbstractButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JTable;
import javax.swing.JToggleButton;
import javax.swing.SwingUtilities;
import mx.edu.tutorias.seguridad.SesionActiva;
import mx.edu.tutorias.servicio.UsuarioServicio;
import mx.edu.tutorias.vista.LoginFrame;
import mx.edu.tutorias.vista.VentanaPrincipal;
import mx.edu.tutorias.vista.componentes.Tema;

/**
 * Herramienta de verificación visual (no es prueba unitaria): entra con cada
 * rol, recorre todos los módulos y abre los diálogos principales, guardando
 * una captura PNG de cada pantalla. Cualquier excepción en la interfaz se
 * reporta y hace fallar el recorrido.
 *
 * Uso: java -cp ... mx.edu.tutorias.RecorridoVisual carpetaDestino
 */
public final class RecorridoVisual {

    private static final List<String> ERRORES = new ArrayList<>();
    private static File destino;

    public static void main(String[] args) throws Exception {
        destino = new File(args.length > 0 ? args[0] : "capturas");
        destino.mkdirs();
        BaseDatosPrueba.recrear();
        Thread.setDefaultUncaughtExceptionHandler((t, e) -> {
            synchronized (ERRORES) {
                ERRORES.add(t.getName() + ": " + e);
            }
            e.printStackTrace();
        });
        SwingUtilities.invokeAndWait(Tema::aplicar);

        // Login
        AtomicReference<LoginFrame> login = new AtomicReference<>();
        SwingUtilities.invokeAndWait(() -> {
            login.set(new LoginFrame());
            login.get().setVisible(true);
        });
        esperar(600);
        capturar(login.get(), "00_login");
        // Ventana de conexión tal como aparece en una computadora nueva (base sin crear).
        mx.edu.tutorias.config.ConfigBD prueba = mx.edu.tutorias.config.ConexionBD.getConfig();
        mx.edu.tutorias.config.ConexionBD.configurar(new mx.edu.tutorias.config.ConfigBD());
        SwingUtilities.invokeLater(() -> new mx.edu.tutorias.vista.dialogos.ConfigConexionDialog(login.get(),
                "La base de datos todavía no existe. Revise los datos de MySQL y presione <b>Crear base de datos</b>.")
                .mostrar());
        esperar(800);
        for (Window w : Window.getWindows()) {
            if (w instanceof JDialog d && d.isShowing()) {
                capturar(d, "00_config_conexion");
                SwingUtilities.invokeAndWait(d::dispose);
            }
        }
        mx.edu.tutorias.config.ConexionBD.configurar(prueba);
        SwingUtilities.invokeAndWait(() -> login.get().dispose());

        recorrer("admin", "admin123", "1_servicios",
                new String[] {"Inicio", "Estudiantes", "Tutores", "Usuarios"},
                new String[][] {{"Estudiantes", "Registrar estudiante"}, {"Tutores", "Registrar tutor"},
                                {"Usuarios", "Nueva cuenta"}});
        recorrer("coordinador", "coord123", "2_coordinador",
                new String[] {"Inicio", "Estudiantes", "Tutores", "Asignaciones", "Sesiones", "Seguimiento", "Historial", "Informes"},
                new String[][] {{"Asignaciones", "Nueva asignación"}});
        recorrer("lgarcia", "tutor123", "3_tutor",
                new String[] {"Inicio", "Mis estudiantes", "Mis asignaciones", "Mis sesiones", "Seguimiento", "Historial"},
                new String[][] {{"Mis sesiones", "Programar sesión"}, {"Seguimiento", "Registrar seguimiento"}});
        recorrer("director", "director123", "4_director",
                new String[] {"Inicio", "Estudiantes", "Tutores", "Asignaciones", "Sesiones", "Seguimiento", "Historial", "Informes"},
                new String[][] {});

        // Historial con un estudiante cargado (coordinador) y detalle de seguimiento (director)
        entrarYMostrar("coordinador", "coord123", ventana -> {
            clic(ventana, "Asignaciones");
            esperar(300);
            seleccionarPrimeraFila(ventana);
            clic(ventana, "Ver historial");
            esperar(500);
            capturar(ventana, "5_historial_con_datos");
            clic(ventana, "Seguimiento");
            esperar(300);
            seleccionarPrimeraFila(ventana);
            abrirDialogo(ventana, "Ver detalle", "5_detalle_seguimiento");
        });

        System.out.println("Capturas en: " + destino.getAbsolutePath());
        if (!ERRORES.isEmpty()) {
            System.out.println("ERRORES EN LA INTERFAZ:");
            ERRORES.forEach(System.out::println);
            System.exit(1);
        }
        System.out.println("RECORRIDO SIN ERRORES");
        System.exit(0);
    }

    private interface Pasos {
        void ejecutar(JFrame ventana) throws Exception;
    }

    private static void recorrer(String usuario, String clave, String prefijo, String[] modulos, String[][] dialogos)
            throws Exception {
        entrarYMostrar(usuario, clave, ventana -> {
            int i = 0;
            for (String m : modulos) {
                clic(ventana, m);
                esperar(350);
                capturar(ventana, prefijo + "_" + (i++) + "_" + m.replace(' ', '_'));
            }
            for (String[] d : dialogos) {
                clic(ventana, d[0]);
                esperar(250);
                abrirDialogo(ventana, d[1], prefijo + "_dlg_" + d[1].replace(' ', '_'));
            }
        });
    }

    private static void entrarYMostrar(String usuario, String clave, Pasos pasos) throws Exception {
        AtomicReference<VentanaPrincipal> v = new AtomicReference<>();
        SwingUtilities.invokeAndWait(() -> {
            new UsuarioServicio().iniciarSesion(usuario, clave);
            VentanaPrincipal ventana = new VentanaPrincipal();
            ventana.setExtendedState(Frame.NORMAL);
            ventana.setSize(1366, 768);
            ventana.setVisible(true);
            v.set(ventana);
        });
        esperar(600);
        pasos.ejecutar(v.get());
        SwingUtilities.invokeAndWait(() -> {
            v.get().dispose();
            SesionActiva.cerrar();
        });
    }

    /** Abre un diálogo modal con el botón indicado, lo captura y lo cierra. */
    private static void abrirDialogo(JFrame ventana, String boton, String nombre) throws Exception {
        SwingUtilities.invokeLater(() -> buscarBoton(ventana, boton).doClick());
        JDialog dialogo = null;
        for (int intento = 0; intento < 30 && dialogo == null; intento++) {
            esperar(100);
            for (Window w : Window.getWindows()) {
                if (w instanceof JDialog d && d.isShowing()) {
                    dialogo = d;
                }
            }
        }
        if (dialogo == null) {
            synchronized (ERRORES) {
                ERRORES.add("No se abrió el diálogo de: " + boton);
            }
            return;
        }
        esperar(300);
        capturar(dialogo, nombre);
        JDialog cerrar = dialogo;
        SwingUtilities.invokeAndWait(cerrar::dispose);
        esperar(200);
    }

    private static void clic(Container raiz, String texto) throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            AbstractButton b = buscarBoton(raiz, texto);
            if (b == null) {
                synchronized (ERRORES) {
                    ERRORES.add("Botón no encontrado: " + texto);
                }
                return;
            }
            b.doClick();
        });
    }

    private static AbstractButton buscarBoton(Container raiz, String texto) {
        AbstractButton preferido = null;
        for (Component c : raiz.getComponents()) {
            if (c instanceof AbstractButton b && texto.equals(b.getText()) && b.isShowing()) {
                if (b instanceof JToggleButton) {
                    return b;
                }
                preferido = b;
            }
            if (c instanceof Container hijo) {
                AbstractButton r = buscarBoton(hijo, texto);
                if (r instanceof JToggleButton) {
                    return r;
                }
                if (r != null && preferido == null) {
                    preferido = r;
                }
            }
        }
        return preferido;
    }

    private static void seleccionarPrimeraFila(Container raiz) throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            JTable t = buscarTabla(raiz);
            if (t != null && t.getRowCount() > 0) {
                t.setRowSelectionInterval(0, 0);
            }
        });
    }

    private static JTable buscarTabla(Container raiz) {
        for (Component c : raiz.getComponents()) {
            if (c instanceof JTable t && t.isShowing()) {
                return t;
            }
            if (c instanceof Container hijo) {
                JTable r = buscarTabla(hijo);
                if (r != null) {
                    return r;
                }
            }
        }
        return null;
    }

    private static void capturar(Window w, String nombre) throws Exception {
        AtomicReference<BufferedImage> img = new AtomicReference<>();
        SwingUtilities.invokeAndWait(() -> {
            BufferedImage b = new BufferedImage(w.getWidth(), w.getHeight(), BufferedImage.TYPE_INT_RGB);
            Graphics2D g = b.createGraphics();
            w.paint(g);
            g.dispose();
            img.set(b);
        });
        ImageIO.write(img.get(), "png", new File(destino, nombre + ".png"));
    }

    private static void esperar(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
