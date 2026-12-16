package mx.edu.tutorias.servicio;

import java.time.LocalDate;
import java.util.List;
import mx.edu.tutorias.dao.AsignacionDAO;
import mx.edu.tutorias.dao.EstudianteDAO;
import mx.edu.tutorias.dao.SesionDAO;
import mx.edu.tutorias.dao.TutorDAO;
import mx.edu.tutorias.modelo.Asignacion;
import mx.edu.tutorias.modelo.EstadoAsignacion;
import mx.edu.tutorias.seguridad.SesionActiva;

/** Reglas de negocio de las asignaciones tutor-estudiante. */
public class AsignacionServicio {

    private final AsignacionDAO dao = new AsignacionDAO();
    private final EstudianteDAO estudianteDAO = new EstudianteDAO();
    private final TutorDAO tutorDAO = new TutorDAO();
    private final SesionDAO sesionDAO = new SesionDAO();

    /** Registra una nueva asignación ACTIVA. */
    public int registrar(String numControl, Integer idTutor, LocalDate fecha) {
        Permisos.requerir(Permiso.EDITAR_ASIGNACIONES);
        Asignacion a = new Asignacion();
        a.setNumControl(numControl);
        a.setIdTutor(Validador.noNulo(idTutor, "Tutor"));
        a.setFechaAsignacion(fecha);
        a.setEstado(EstadoAsignacion.ACTIVA);
        validar(a);
        if (dao.tieneAsignacionActiva(a.getNumControl(), 0)) {
            throw new ValidacionException("El estudiante " + a.getNumControl()
                    + " ya tiene un tutor asignado (asignación activa). Finalice o desactive esa asignación primero.");
        }
        return dao.insertar(a);
    }

    /**
     * Modifica estudiante, tutor o fecha. El estudiante y el tutor solo pueden cambiarse
     * si la asignación todavía no tiene sesiones, para no alterar el historial.
     */
    public void actualizar(Asignacion cambios) {
        Permisos.requerir(Permiso.EDITAR_ASIGNACIONES);
        Asignacion actual = dao.buscarPorId(cambios.getIdAsignacion())
                .orElseThrow(() -> new ValidacionException("La asignación no existe."));
        validar(cambios);
        boolean cambiaPersonas = !actual.getNumControl().equals(cambios.getNumControl())
                || actual.getIdTutor() != cambios.getIdTutor();
        if (cambiaPersonas && sesionDAO.contarPorAsignacion(actual.getIdAsignacion()) > 0) {
            throw new ValidacionException("La asignación ya tiene sesiones registradas: no se puede cambiar el "
                    + "estudiante ni el tutor. Finalice esta asignación y registre una nueva.");
        }
        if (actual.getEstado() == EstadoAsignacion.ACTIVA
                && dao.tieneAsignacionActiva(cambios.getNumControl(), actual.getIdAsignacion())) {
            throw new ValidacionException("El estudiante " + cambios.getNumControl() + " ya tiene otra asignación activa.");
        }
        dao.actualizar(cambios);
    }

    /**
     * Cambia el estado. Al dejar de estar ACTIVA, las sesiones pendientes se pueden
     * cancelar en la misma operación.
     */
    public void cambiarEstado(int idAsignacion, EstadoAsignacion nuevo, boolean cancelarPendientes) {
        Permisos.requerir(Permiso.EDITAR_ASIGNACIONES);
        Validador.noNulo(nuevo, "Estado");
        Asignacion actual = dao.buscarPorId(idAsignacion)
                .orElseThrow(() -> new ValidacionException("La asignación no existe."));
        if (actual.getEstado() == nuevo) {
            throw new ValidacionException("La asignación ya se encuentra en estado " + nuevo.getEtiqueta() + ".");
        }
        if (nuevo == EstadoAsignacion.ACTIVA && dao.tieneAsignacionActiva(actual.getNumControl(), idAsignacion)) {
            throw new ValidacionException("No se puede reactivar: el estudiante ya tiene otra asignación activa.");
        }
        dao.cambiarEstado(idAsignacion, nuevo, cancelarPendientes && nuevo != EstadoAsignacion.ACTIVA);
    }

    public int sesionesPendientes(int idAsignacion) {
        Permisos.requerir(Permiso.VER_ASIGNACIONES);
        return sesionDAO.contarPendientes(idAsignacion);
    }

    public Asignacion buscar(int idAsignacion) {
        Permisos.requerir(Permiso.VER_ASIGNACIONES);
        Asignacion a = dao.buscarPorId(idAsignacion)
                .orElseThrow(() -> new ValidacionException("La asignación no existe."));
        Integer idTutor = SesionActiva.getIdTutor();
        if (idTutor != null && a.getIdTutor() != idTutor) {
            throw new AccesoDenegadoException("Esta asignación no le corresponde.");
        }
        return a;
    }

    /** Lista asignaciones; un tutor solo ve las suyas. */
    public List<Asignacion> listar(String filtro, EstadoAsignacion estado) {
        Permisos.requerir(Permiso.VER_ASIGNACIONES);
        return dao.listar(filtro, estado, SesionActiva.getIdTutor());
    }

    /** Asignaciones activas del tutor en sesión (para programar sesiones). */
    public List<Asignacion> listarActivasDelTutor() {
        Permisos.requerir(Permiso.EDITAR_SESIONES);
        Integer idTutor = SesionActiva.getIdTutor();
        if (idTutor == null) {
            throw new AccesoDenegadoException("Solo un tutor puede programar sesiones.");
        }
        return dao.listar("", EstadoAsignacion.ACTIVA, idTutor);
    }

    private void validar(Asignacion a) {
        a.setNumControl(Validador.numControl(a.getNumControl()));
        Validador.noNulo(a.getFechaAsignacion(), "Fecha de asignación");
        if (a.getFechaAsignacion().isAfter(LocalDate.now())) {
            throw new ValidacionException("La fecha de asignación no puede ser posterior a hoy.");
        }
        if (!estudianteDAO.existe(a.getNumControl())) {
            throw new ValidacionException("No se puede asignar: el estudiante " + a.getNumControl() + " no existe.");
        }
        if (tutorDAO.buscarPorId(a.getIdTutor()).isEmpty()) {
            throw new ValidacionException("No se puede asignar: el tutor seleccionado no está registrado.");
        }
    }
}
