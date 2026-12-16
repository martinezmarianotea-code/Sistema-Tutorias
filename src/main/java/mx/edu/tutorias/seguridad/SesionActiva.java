package mx.edu.tutorias.seguridad;

import mx.edu.tutorias.modelo.Rol;
import mx.edu.tutorias.modelo.Usuario;

/**
 * Guarda el usuario que inició sesión mientras el programa está abierto.
 */
public final class SesionActiva {

    private static Usuario usuario;

    private SesionActiva() {
    }

    public static synchronized void iniciar(Usuario u) {
        usuario = u;
    }

    public static synchronized void cerrar() {
        usuario = null;
    }

    public static synchronized Usuario getUsuario() {
        return usuario;
    }

    public static synchronized boolean hayUsuario() {
        return usuario != null;
    }

    public static synchronized Rol getRol() {
        return usuario == null ? null : usuario.getRol();
    }

    /** ID del tutor vinculado si el usuario es tutor; null en otro caso. */
    public static synchronized Integer getIdTutor() {
        return usuario != null && usuario.esTutor() ? usuario.getIdTutor() : null;
    }

    public static synchronized boolean esTutor() {
        return usuario != null && usuario.esTutor();
    }
}
