package mx.edu.tutorias.servicio;

import java.util.List;
import mx.edu.tutorias.dao.SeguimientoDAO;
import mx.edu.tutorias.dao.SesionDAO;
import mx.edu.tutorias.modelo.EstadoSesion;
import mx.edu.tutorias.modelo.Seguimiento;
import mx.edu.tutorias.modelo.Sesion;
import mx.edu.tutorias.seguridad.SesionActiva;

/** Reglas de negocio del seguimiento de estudiantes. */
public class SeguimientoServicio {

    public static final int MAX_TEXTO = 2000;

    private final SeguimientoDAO dao = new SeguimientoDAO();
    private final SesionDAO sesionDAO = new SesionDAO();

    public int registrar(Seguimiento sg) {
        Permisos.requerir(Permiso.EDITAR_SEGUIMIENTOS);
        Sesion s = sesionDAO.buscarPorId(sg.getIdSesion())
                .orElseThrow(() -> new ValidacionException("Seleccione una sesión válida."));
        verificarPropietario(s.getIdTutor());
        if (s.getEstado() != EstadoSesion.REALIZADA) {
            throw new ValidacionException("Solo se puede registrar seguimiento de sesiones realizadas.");
        }
        normalizar(sg);
        return dao.insertar(sg);
    }

    public void actualizar(Seguimiento sg) {
        Permisos.requerir(Permiso.EDITAR_SEGUIMIENTOS);
        Seguimiento actual = dao.buscarPorId(sg.getIdSeguimiento())
                .orElseThrow(() -> new ValidacionException("El seguimiento no existe."));
        verificarPropietario(actual.getIdTutor());
        normalizar(sg);
        dao.actualizar(sg);
    }

    public Seguimiento buscar(int id) {
        Permisos.requerir(Permiso.VER_SEGUIMIENTOS);
        Seguimiento sg = dao.buscarPorId(id)
                .orElseThrow(() -> new ValidacionException("El seguimiento no existe."));
        Integer idTutor = SesionActiva.getIdTutor();
        if (idTutor != null && sg.getIdTutor() != idTutor) {
            throw new AccesoDenegadoException("Este seguimiento no le corresponde.");
        }
        return sg;
    }

    /** Lista seguimientos; un tutor solo ve los suyos. */
    public List<Seguimiento> listar(String filtro, boolean soloAtencion) {
        Permisos.requerir(Permiso.VER_SEGUIMIENTOS);
        return dao.listar(filtro, SesionActiva.getIdTutor(), soloAtencion);
    }

    /** Estudiantes cuyo seguimiento más reciente indica que requieren atención. */
    public List<Seguimiento> estudiantesConAtencion() {
        Permisos.requerir(Permiso.VER_SEGUIMIENTOS);
        return dao.listarEstudiantesConAtencion(SesionActiva.getIdTutor());
    }

    private void verificarPropietario(int idTutorRegistro) {
        Integer idTutor = SesionActiva.getIdTutor();
        if (idTutor == null || idTutor != idTutorRegistro) {
            throw new AccesoDenegadoException("Solo el tutor responsable puede registrar o modificar el seguimiento.");
        }
    }

    private void normalizar(Seguimiento sg) {
        sg.setObservaciones(Validador.textoLargo(sg.getObservaciones(), "Observaciones", MAX_TEXTO));
        sg.setAcuerdos(Validador.textoLargo(sg.getAcuerdos(), "Acuerdos", MAX_TEXTO));
        sg.setAvances(Validador.textoLargo(sg.getAvances(), "Avances", MAX_TEXTO));
    }
}
