package mx.edu.tutorias.servicio;

import java.util.List;
import mx.edu.tutorias.dao.AsignacionDAO;
import mx.edu.tutorias.dao.EstudianteDAO;
import mx.edu.tutorias.modelo.Estudiante;
import mx.edu.tutorias.seguridad.SesionActiva;

/** Reglas de negocio del módulo de estudiantes. */
public class EstudianteServicio {

    public static final int SEMESTRE_MIN = 1;
    public static final int SEMESTRE_MAX = 12;

    private final EstudianteDAO dao = new EstudianteDAO();
    private final AsignacionDAO asignacionDAO = new AsignacionDAO();

    public void registrar(Estudiante e) {
        Permisos.requerir(Permiso.EDITAR_ESTUDIANTES);
        normalizar(e);
        if (dao.existe(e.getNumControl())) {
            throw new ValidacionException("Ya existe un estudiante con el número de control " + e.getNumControl() + ".");
        }
        dao.insertar(e);
    }

    public void actualizar(Estudiante e) {
        Permisos.requerir(Permiso.EDITAR_ESTUDIANTES);
        normalizar(e);
        if (!dao.existe(e.getNumControl())) {
            throw new ValidacionException("El estudiante " + e.getNumControl() + " no existe.");
        }
        dao.actualizar(e);
    }

    /** Busca por número de control. Un tutor solo puede consultar a sus estudiantes. */
    public Estudiante buscar(String numControl) {
        Permisos.requerir(Permiso.VER_ESTUDIANTES);
        String clave = Validador.numControl(numControl);
        Estudiante e = dao.buscarPorNumControl(clave)
                .orElseThrow(() -> new ValidacionException("No existe un estudiante con el número de control " + clave + "."));
        Integer idTutor = SesionActiva.getIdTutor();
        if (idTutor != null && !asignacionDAO.tutorAtiendeEstudiante(idTutor, clave)) {
            throw new AccesoDenegadoException("El estudiante " + clave + " no está asignado a usted.");
        }
        return e;
    }

    /** Lista estudiantes; un tutor solo ve los que tiene asignados actualmente. */
    public List<Estudiante> listar(String filtro) {
        Permisos.requerir(Permiso.VER_ESTUDIANTES);
        Integer idTutor = SesionActiva.getIdTutor();
        return idTutor != null ? dao.listarPorTutor(idTutor, filtro, true) : dao.listar(filtro);
    }

    /** Estudiantes sin tutor activo (para nuevas asignaciones). */
    public List<Estudiante> listarSinTutor(String filtro) {
        Permisos.requerir(Permiso.EDITAR_ASIGNACIONES);
        return dao.listarSinAsignacionActiva(filtro);
    }

    /** Valida y limpia los datos capturados (modifica el objeto). */
    static void normalizar(Estudiante e) {
        e.setNumControl(Validador.numControl(e.getNumControl()));
        e.setNombre(Validador.nombre(e.getNombre(), "Nombre", 60));
        e.setApellidos(Validador.nombre(e.getApellidos(), "Apellidos", 80));
        e.setSemestre(Validador.rango(e.getSemestre(), SEMESTRE_MIN, SEMESTRE_MAX, "Semestre"));
        e.setGrupo(Validador.grupo(e.getGrupo()));
        e.setTelefono(Validador.telefono(e.getTelefono()));
    }
}
