package mx.edu.tutorias.servicio;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import mx.edu.tutorias.dao.AsignacionDAO;
import mx.edu.tutorias.dao.SesionDAO;
import mx.edu.tutorias.modelo.Asignacion;
import mx.edu.tutorias.modelo.EstadoAsignacion;
import mx.edu.tutorias.modelo.EstadoSesion;
import mx.edu.tutorias.modelo.Sesion;
import mx.edu.tutorias.seguridad.SesionActiva;

/** Reglas de negocio de las sesiones de tutoría. */
public class SesionServicio {

    private final SesionDAO dao = new SesionDAO();
    private final AsignacionDAO asignacionDAO = new AsignacionDAO();

    /**
     * Programa una sesión (PENDIENTE, fecha de hoy en adelante) o registra
     * una ya realizada (REALIZADA, fecha de hoy o anterior).
     */
    public int registrar(Sesion s) {
        Permisos.requerir(Permiso.EDITAR_SESIONES);
        Validador.noNulo(s.getEstado(), "Estado");
        if (s.getEstado() == EstadoSesion.CANCELADA) {
            throw new ValidacionException("Una sesión nueva debe registrarse como Pendiente o Realizada.");
        }
        Asignacion a = asignacionDelTutor(s.getIdAsignacion());
        if (a.getEstado() != EstadoAsignacion.ACTIVA) {
            throw new ValidacionException("Solo se pueden registrar sesiones en asignaciones activas.");
        }
        validarDatos(s);
        validarFechaSegunEstado(s.getFecha(), s.getEstado());
        validarEmpalme(a.getIdTutor(), s, 0);
        return dao.insertar(s);
    }

    /** Modifica fecha, hora y tema. El estado se cambia con marcarRealizada / cancelar. */
    public void actualizar(Sesion cambios) {
        Permisos.requerir(Permiso.EDITAR_SESIONES);
        Sesion actual = sesionDelTutor(cambios.getIdSesion());
        if (actual.getEstado() == EstadoSesion.CANCELADA) {
            throw new ValidacionException("No se puede modificar una sesión cancelada.");
        }
        validarDatos(cambios);
        validarFechaSegunEstado(cambios.getFecha(), actual.getEstado());
        cambios.setIdAsignacion(actual.getIdAsignacion());
        cambios.setEstado(actual.getEstado());
        validarEmpalme(actual.getIdTutor(), cambios, actual.getIdSesion());
        dao.actualizar(cambios);
    }

    public void marcarRealizada(int idSesion) {
        Permisos.requerir(Permiso.EDITAR_SESIONES);
        Sesion s = sesionDelTutor(idSesion);
        if (s.getEstado() != EstadoSesion.PENDIENTE) {
            throw new ValidacionException("Solo una sesión pendiente puede marcarse como realizada.");
        }
        if (s.getFecha().isAfter(LocalDate.now())) {
            throw new ValidacionException("No se puede marcar como realizada una sesión con fecha futura ("
                    + s.getFecha() + "). Modifique la fecha si ya se llevó a cabo.");
        }
        dao.cambiarEstado(idSesion, EstadoSesion.REALIZADA);
    }

    public void cancelar(int idSesion) {
        Permisos.requerir(Permiso.EDITAR_SESIONES);
        Sesion s = sesionDelTutor(idSesion);
        if (s.getEstado() != EstadoSesion.PENDIENTE) {
            throw new ValidacionException("Solo se pueden cancelar sesiones pendientes.");
        }
        dao.cambiarEstado(idSesion, EstadoSesion.CANCELADA);
    }

    public Sesion buscar(int idSesion) {
        Permisos.requerir(Permiso.VER_SESIONES);
        Sesion s = dao.buscarPorId(idSesion)
                .orElseThrow(() -> new ValidacionException("La sesión no existe."));
        Integer idTutor = SesionActiva.getIdTutor();
        if (idTutor != null && s.getIdTutor() != idTutor) {
            throw new AccesoDenegadoException("Esta sesión no le corresponde.");
        }
        return s;
    }

    /** Lista sesiones; un tutor solo ve las suyas. */
    public List<Sesion> listar(String filtro, EstadoSesion estado, LocalDate desde, LocalDate hasta) {
        Permisos.requerir(Permiso.VER_SESIONES);
        return dao.listar(filtro, estado, SesionActiva.getIdTutor(), desde, hasta);
    }

    /** Sesiones realizadas del tutor en sesión (para registrar seguimiento). */
    public List<Sesion> listarRealizadasDelTutor() {
        Permisos.requerir(Permiso.EDITAR_SEGUIMIENTOS);
        Integer idTutor = SesionActiva.getIdTutor();
        if (idTutor == null) {
            throw new AccesoDenegadoException("Solo un tutor puede registrar seguimientos.");
        }
        return dao.listar("", EstadoSesion.REALIZADA, idTutor, null, null);
    }

    public List<Sesion> proximas(int limite) {
        Permisos.requerir(Permiso.VER_SESIONES);
        return dao.proximas(SesionActiva.getIdTutor(), limite);
    }

    // ------------------------------------------------------------------

    private Asignacion asignacionDelTutor(int idAsignacion) {
        Asignacion a = asignacionDAO.buscarPorId(idAsignacion)
                .orElseThrow(() -> new ValidacionException("Seleccione una asignación válida."));
        verificarPropietario(a.getIdTutor());
        return a;
    }

    private Sesion sesionDelTutor(int idSesion) {
        Sesion s = dao.buscarPorId(idSesion)
                .orElseThrow(() -> new ValidacionException("La sesión no existe."));
        verificarPropietario(s.getIdTutor());
        return s;
    }

    private void verificarPropietario(int idTutorRegistro) {
        Integer idTutor = SesionActiva.getIdTutor();
        if (idTutor == null || idTutor != idTutorRegistro) {
            throw new AccesoDenegadoException("Solo el tutor responsable puede modificar esta información.");
        }
    }

    private void validarDatos(Sesion s) {
        Validador.noNulo(s.getFecha(), "Fecha");
        Validador.noNulo(s.getHora(), "Hora");
        s.setHora(s.getHora().withSecond(0).withNano(0));
        s.setTema(Validador.requerido(s.getTema(), "Tema", 150));
        LocalTime hora = s.getHora();
        if (hora.isBefore(LocalTime.of(6, 0)) || hora.isAfter(LocalTime.of(21, 0))) {
            throw new ValidacionException("La hora de la sesión debe estar entre las 06:00 y las 21:00.");
        }
    }

    private void validarFechaSegunEstado(LocalDate fecha, EstadoSesion estado) {
        LocalDate hoy = LocalDate.now();
        if (estado == EstadoSesion.PENDIENTE && fecha.isBefore(hoy)) {
            throw new ValidacionException("Una sesión pendiente debe programarse para hoy o una fecha posterior.");
        }
        if (estado == EstadoSesion.REALIZADA && fecha.isAfter(hoy)) {
            throw new ValidacionException("Una sesión realizada no puede tener fecha futura.");
        }
    }

    private void validarEmpalme(int idTutor, Sesion s, int excluirId) {
        if (dao.existeEmpalme(idTutor, s.getFecha(), s.getHora(), excluirId)) {
            throw new ValidacionException("Ya tiene otra sesión registrada el " + s.getFecha()
                    + " a las " + s.getHora() + ". Elija otro horario.");
        }
    }
}
