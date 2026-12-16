package mx.edu.tutorias.vista.componentes;

import java.awt.Component;
import java.awt.Cursor;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.SwingUtilities;
import mx.edu.tutorias.dao.DatosException;
import mx.edu.tutorias.servicio.AccesoDenegadoException;
import mx.edu.tutorias.servicio.ValidacionException;

/**
 * Ejecuta una acción de la interfaz mostrando el cursor de espera y
 * convirtiendo cualquier excepción en un mensaje claro para el usuario.
 */
public final class Acciones {

    private static final Logger LOG = Logger.getLogger(Acciones.class.getName());

    /** Acción que puede lanzar excepciones. */
    @FunctionalInterface
    public interface Accion {
        void ejecutar() throws Exception;
    }

    private Acciones() {
    }

    /** @return true si la acción terminó sin errores. */
    public static boolean intentar(Component padre, Accion accion) {
        Component raiz = padre == null ? null : SwingUtilities.getRoot(padre);
        Cursor anterior = raiz == null ? null : raiz.getCursor();
        if (raiz != null) {
            raiz.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        }
        try {
            accion.ejecutar();
            return true;
        } catch (ValidacionException e) {
            Mensajes.advertencia(padre, e.getMessage());
        } catch (AccesoDenegadoException e) {
            Mensajes.error(padre, "Acceso denegado.\n" + e.getMessage());
        } catch (DatosException e) {
            LOG.log(Level.WARNING, "Error de datos", e);
            Mensajes.error(padre, e.getMessage());
        } catch (Exception e) {
            LOG.log(Level.SEVERE, "Error inesperado", e);
            Mensajes.error(padre, "Ocurrió un error inesperado:\n" + e.getMessage());
        } finally {
            if (raiz != null) {
                raiz.setCursor(anterior);
            }
        }
        return false;
    }

    /** Texto de error para mostrar dentro de un formulario (sin abrir diálogo). */
    public static String mensajeDe(Exception e) {
        if (e instanceof ValidacionException || e instanceof DatosException) {
            return e.getMessage();
        }
        if (e instanceof AccesoDenegadoException) {
            return "Acceso denegado. " + e.getMessage();
        }
        LOG.log(Level.SEVERE, "Error inesperado", e);
        return "Error inesperado: " + e.getMessage();
    }
}
