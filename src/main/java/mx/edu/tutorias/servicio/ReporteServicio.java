package mx.edu.tutorias.servicio;

import java.time.LocalDate;
import java.util.List;
import mx.edu.tutorias.dao.ReporteDAO;
import mx.edu.tutorias.dao.SeguimientoDAO;
import mx.edu.tutorias.dao.SesionDAO;
import mx.edu.tutorias.modelo.ActividadTutor;
import mx.edu.tutorias.modelo.EstadoSesion;
import mx.edu.tutorias.modelo.ResumenGeneral;
import mx.edu.tutorias.modelo.Seguimiento;
import mx.edu.tutorias.modelo.Sesion;

/** Informes para el Coordinador de Tutorías y el Director. */
public class ReporteServicio {

    /** Contenido completo de un informe para un periodo. */
    public record Informe(
            LocalDate desde,
            LocalDate hasta,
            ResumenGeneral resumen,
            List<ActividadTutor> actividad,
            List<Sesion> sesiones,
            List<Seguimiento> atencion) {
    }

    private final ReporteDAO dao = new ReporteDAO();
    private final SesionDAO sesionDAO = new SesionDAO();
    private final SeguimientoDAO seguimientoDAO = new SeguimientoDAO();

    public Informe generar(LocalDate desde, LocalDate hasta, EstadoSesion estadoSesiones) {
        Permisos.requerir(Permiso.VER_REPORTES);
        if (desde != null && hasta != null && desde.isAfter(hasta)) {
            throw new ValidacionException("La fecha inicial no puede ser posterior a la fecha final.");
        }
        return new Informe(desde, hasta,
                dao.resumen(desde, hasta),
                dao.actividadPorTutor(desde, hasta),
                sesionDAO.listar("", estadoSesiones, null, desde, hasta),
                seguimientoDAO.listarEstudiantesConAtencion(null));
    }
}
