package mx.edu.tutorias.servicio;

import java.util.List;
import mx.edu.tutorias.dao.TutorDAO;
import mx.edu.tutorias.modelo.Tutor;

/** Reglas de negocio del módulo de tutores. */
public class TutorServicio {

    private final TutorDAO dao = new TutorDAO();

    public int registrar(Tutor t) {
        Permisos.requerir(Permiso.EDITAR_TUTORES);
        normalizar(t);
        if (dao.existeCorreo(t.getCorreo(), 0)) {
            throw new ValidacionException("Ya existe un tutor registrado con el correo " + t.getCorreo() + ".");
        }
        return dao.insertar(t);
    }

    public void actualizar(Tutor t) {
        Permisos.requerir(Permiso.EDITAR_TUTORES);
        normalizar(t);
        if (dao.buscarPorId(t.getIdTutor()).isEmpty()) {
            throw new ValidacionException("El tutor con ID " + t.getIdTutor() + " no existe.");
        }
        if (dao.existeCorreo(t.getCorreo(), t.getIdTutor())) {
            throw new ValidacionException("Ya existe otro tutor registrado con el correo " + t.getCorreo() + ".");
        }
        dao.actualizar(t);
    }

    public Tutor buscar(int idTutor) {
        Permisos.requerir(Permiso.VER_TUTORES);
        return dao.buscarPorId(idTutor)
                .orElseThrow(() -> new ValidacionException("No existe un tutor con ID " + idTutor + "."));
    }

    public List<Tutor> listar(String filtro) {
        Permisos.requerir(Permiso.VER_TUTORES);
        return dao.listar(filtro);
    }

    /** Lista para combos de selección (asignaciones), sin exigir permiso de ver tutores. */
    public List<Tutor> listarParaAsignar() {
        Permisos.requerir(Permiso.EDITAR_ASIGNACIONES);
        return dao.listar("");
    }

    public List<Tutor> listarSinCuenta() {
        Permisos.requerir(Permiso.ADMINISTRAR_USUARIOS);
        return dao.listarSinCuenta();
    }

    static void normalizar(Tutor t) {
        t.setNombre(Validador.nombre(t.getNombre(), "Nombre", 60));
        t.setApellidos(Validador.nombre(t.getApellidos(), "Apellidos", 80));
        t.setTelefono(Validador.telefono(t.getTelefono()));
        t.setCorreo(Validador.correo(t.getCorreo()));
        t.setEspecialidad(Validador.requerido(t.getEspecialidad(), "Especialidad", 80));
    }
}
