package mx.edu.tutorias.servicio;

import java.util.List;
import mx.edu.tutorias.dao.AsignacionDAO;
import mx.edu.tutorias.dao.ReporteDAO;
import mx.edu.tutorias.dao.SeguimientoDAO;
import mx.edu.tutorias.dao.SesionDAO;
import mx.edu.tutorias.modelo.EstadoAsignacion;
import mx.edu.tutorias.modelo.EstadoSesion;
import mx.edu.tutorias.modelo.ResumenGeneral;
import mx.edu.tutorias.modelo.Sesion;
import mx.edu.tutorias.seguridad.SesionActiva;

/** Indicadores de la pantalla de inicio, según el rol del usuario. */
public class InicioServicio {

    /** Un indicador (tarjeta) de la pantalla de inicio. */
    public record Indicador(String titulo, int valor, String detalle) {
    }

    private final ReporteDAO reporteDAO = new ReporteDAO();
    private final AsignacionDAO asignacionDAO = new AsignacionDAO();
    private final SesionDAO sesionDAO = new SesionDAO();
    private final SeguimientoDAO seguimientoDAO = new SeguimientoDAO();

    public List<Indicador> indicadores() {
        Integer idTutor = SesionActiva.getIdTutor();
        if (idTutor != null) {
            return List.of(
                    new Indicador("Mis estudiantes", asignacionDAO.listar("", EstadoAsignacion.ACTIVA, idTutor).size(),
                            "con asignación activa"),
                    new Indicador("Sesiones pendientes", sesionDAO.contar(EstadoSesion.PENDIENTE, idTutor), "por realizar"),
                    new Indicador("Sesiones realizadas", sesionDAO.contar(EstadoSesion.REALIZADA, idTutor), "en total"),
                    new Indicador("Requieren atención", seguimientoDAO.listarEstudiantesConAtencion(idTutor).size(),
                            "según su último seguimiento"));
        }
        ResumenGeneral r = reporteDAO.resumen(null, null);
        return List.of(
                new Indicador("Estudiantes", r.getEstudiantes(), "registrados"),
                new Indicador("Tutores", r.getTutores(), "registrados"),
                new Indicador("Asignaciones activas", r.getAsignacionesActivas(),
                        (r.getEstudiantes() - r.getAsignacionesActivas()) + " estudiantes sin tutor"),
                new Indicador("Sesiones pendientes", r.getSesionesPendientes(),
                        r.getSesionesRealizadas() + " realizadas"),
                new Indicador("Requieren atención", r.getEstudiantesConAtencion(), "estudiantes"));
    }

    /** Próximas sesiones, si el rol puede verlas; lista vacía en otro caso. */
    public List<Sesion> proximasSesiones(int limite) {
        if (!Permisos.puede(Permiso.VER_SESIONES)) {
            return List.of();
        }
        return sesionDAO.proximas(SesionActiva.getIdTutor(), limite);
    }
}
