package mx.edu.tutorias.servicio;

import java.util.List;
import java.util.Optional;
import mx.edu.tutorias.dao.AsignacionDAO;
import mx.edu.tutorias.dao.EstudianteDAO;
import mx.edu.tutorias.dao.SeguimientoDAO;
import mx.edu.tutorias.dao.SesionDAO;
import mx.edu.tutorias.modelo.Asignacion;
import mx.edu.tutorias.modelo.EstadoAsignacion;
import mx.edu.tutorias.modelo.Estudiante;
import mx.edu.tutorias.modelo.Seguimiento;
import mx.edu.tutorias.modelo.Sesion;
import mx.edu.tutorias.seguridad.SesionActiva;

/** Consulta del historial completo de tutorías de un estudiante. */
public class HistorialServicio {

    /** Todo lo que se muestra del historial de un estudiante. */
    public record Historial(
            Estudiante estudiante,
            Optional<Asignacion> asignacionActual,
            List<Asignacion> asignaciones,
            List<Sesion> sesiones,
            List<Seguimiento> seguimientos) {
    }

    private final EstudianteDAO estudianteDAO = new EstudianteDAO();
    private final AsignacionDAO asignacionDAO = new AsignacionDAO();
    private final SesionDAO sesionDAO = new SesionDAO();
    private final SeguimientoDAO seguimientoDAO = new SeguimientoDAO();

    public Historial consultar(String numControl) {
        Permisos.requerir(Permiso.VER_HISTORIAL);
        String clave = Validador.numControl(numControl);
        Estudiante e = estudianteDAO.buscarPorNumControl(clave)
                .orElseThrow(() -> new ValidacionException("No existe un estudiante con el número de control " + clave + "."));
        Integer idTutor = SesionActiva.getIdTutor();
        if (idTutor != null && !asignacionDAO.tutorAtiendeEstudiante(idTutor, clave)) {
            throw new AccesoDenegadoException("Solo puede consultar el historial de sus estudiantes asignados.");
        }
        List<Asignacion> asignaciones = asignacionDAO.listarPorEstudiante(clave);
        Optional<Asignacion> actual = asignaciones.stream()
                .filter(a -> a.getEstado() == EstadoAsignacion.ACTIVA)
                .findFirst();
        return new Historial(e, actual, asignaciones,
                sesionDAO.listarPorEstudiante(clave),
                seguimientoDAO.listarPorEstudiante(clave));
    }
}
