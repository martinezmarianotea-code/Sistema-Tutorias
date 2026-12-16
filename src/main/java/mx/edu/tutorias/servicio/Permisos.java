package mx.edu.tutorias.servicio;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;
import mx.edu.tutorias.modelo.Rol;
import mx.edu.tutorias.seguridad.SesionActiva;

import static mx.edu.tutorias.servicio.Permiso.*;

/**
 * Matriz de permisos: qué puede hacer cada rol.
 * Es la única fuente de verdad; la interfaz y los servicios la consultan.
 */
public final class Permisos {

    private static final Map<Rol, Set<Permiso>> MATRIZ = new EnumMap<>(Rol.class);

    static {
        MATRIZ.put(Rol.SERVICIOS_ESCOLARES, EnumSet.of(
                VER_ESTUDIANTES, EDITAR_ESTUDIANTES,
                VER_TUTORES, EDITAR_TUTORES,
                ADMINISTRAR_USUARIOS));

        MATRIZ.put(Rol.COORDINADOR, EnumSet.of(
                VER_ESTUDIANTES, VER_TUTORES,
                VER_ASIGNACIONES, EDITAR_ASIGNACIONES,
                VER_SESIONES, VER_SEGUIMIENTOS,
                VER_HISTORIAL, VER_REPORTES));

        MATRIZ.put(Rol.TUTOR, EnumSet.of(
                VER_ESTUDIANTES, VER_ASIGNACIONES,
                VER_SESIONES, EDITAR_SESIONES,
                VER_SEGUIMIENTOS, EDITAR_SEGUIMIENTOS,
                VER_HISTORIAL));

        MATRIZ.put(Rol.DIRECTOR, EnumSet.of(
                VER_ESTUDIANTES, VER_TUTORES,
                VER_ASIGNACIONES, VER_SESIONES, VER_SEGUIMIENTOS,
                VER_HISTORIAL, VER_REPORTES));
    }

    private Permisos() {
    }

    public static boolean tiene(Rol rol, Permiso permiso) {
        return rol != null && MATRIZ.getOrDefault(rol, EnumSet.noneOf(Permiso.class)).contains(permiso);
    }

    /** ¿El usuario en sesión tiene el permiso? */
    public static boolean puede(Permiso permiso) {
        return tiene(SesionActiva.getRol(), permiso);
    }

    /** Lanza AccesoDenegadoException si el usuario en sesión no tiene el permiso. */
    public static void requerir(Permiso permiso) {
        if (!SesionActiva.hayUsuario()) {
            throw new AccesoDenegadoException("No hay una sesión iniciada.");
        }
        if (!puede(permiso)) {
            throw new AccesoDenegadoException("Su rol (" + SesionActiva.getRol().getEtiqueta()
                    + ") no tiene permiso para realizar esta operación.");
        }
    }
}
