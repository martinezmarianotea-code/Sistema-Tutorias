package mx.edu.tutorias;

import static mx.edu.tutorias.servicio.Permiso.*;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import mx.edu.tutorias.modelo.Rol;
import mx.edu.tutorias.servicio.Permisos;
import org.junit.jupiter.api.Test;

/** Verifica la matriz de permisos contra la especificación. */
class PermisosTest {

    @Test
    void serviciosEscolaresRegistraEstudiantesYTutores() {
        assertTrue(Permisos.tiene(Rol.SERVICIOS_ESCOLARES, EDITAR_ESTUDIANTES));
        assertTrue(Permisos.tiene(Rol.SERVICIOS_ESCOLARES, EDITAR_TUTORES));
        assertTrue(Permisos.tiene(Rol.SERVICIOS_ESCOLARES, ADMINISTRAR_USUARIOS));
        assertFalse(Permisos.tiene(Rol.SERVICIOS_ESCOLARES, EDITAR_ASIGNACIONES));
        assertFalse(Permisos.tiene(Rol.SERVICIOS_ESCOLARES, EDITAR_SESIONES));
    }

    @Test
    void coordinadorAsignaYConsultaPeroNoRegistraSesiones() {
        assertTrue(Permisos.tiene(Rol.COORDINADOR, EDITAR_ASIGNACIONES));
        assertTrue(Permisos.tiene(Rol.COORDINADOR, VER_REPORTES));
        assertTrue(Permisos.tiene(Rol.COORDINADOR, VER_SEGUIMIENTOS));
        assertFalse(Permisos.tiene(Rol.COORDINADOR, EDITAR_SESIONES));
        assertFalse(Permisos.tiene(Rol.COORDINADOR, EDITAR_ESTUDIANTES));
    }

    @Test
    void tutorRegistraSesionesYSeguimiento() {
        assertTrue(Permisos.tiene(Rol.TUTOR, EDITAR_SESIONES));
        assertTrue(Permisos.tiene(Rol.TUTOR, EDITAR_SEGUIMIENTOS));
        assertTrue(Permisos.tiene(Rol.TUTOR, VER_HISTORIAL));
        assertFalse(Permisos.tiene(Rol.TUTOR, VER_REPORTES));
        assertFalse(Permisos.tiene(Rol.TUTOR, EDITAR_ASIGNACIONES));
    }

    @Test
    void directorSoloConsulta() {
        assertTrue(Permisos.tiene(Rol.DIRECTOR, VER_REPORTES));
        assertTrue(Permisos.tiene(Rol.DIRECTOR, VER_HISTORIAL));
        for (var p : new mx.edu.tutorias.servicio.Permiso[] {EDITAR_ESTUDIANTES, EDITAR_TUTORES,
                EDITAR_ASIGNACIONES, EDITAR_SESIONES, EDITAR_SEGUIMIENTOS, ADMINISTRAR_USUARIOS}) {
            assertFalse(Permisos.tiene(Rol.DIRECTOR, p), p.name());
        }
    }
}
