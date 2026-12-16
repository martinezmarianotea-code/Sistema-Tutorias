package mx.edu.tutorias.servicio;

import java.util.List;
import mx.edu.tutorias.dao.TutorDAO;
import mx.edu.tutorias.dao.UsuarioDAO;
import mx.edu.tutorias.modelo.EstadoUsuario;
import mx.edu.tutorias.modelo.Rol;
import mx.edu.tutorias.modelo.Usuario;
import mx.edu.tutorias.seguridad.Contrasenas;
import mx.edu.tutorias.seguridad.SesionActiva;

/** Inicio de sesión y administración de cuentas de usuario. */
public class UsuarioServicio {

    private final UsuarioDAO dao = new UsuarioDAO();
    private final TutorDAO tutorDAO = new TutorDAO();

    /**
     * Verifica las credenciales contra la tabla USUARIO. Si son correctas,
     * guarda el usuario en la sesión activa y lo regresa.
     */
    public Usuario iniciarSesion(String nombreUsuario, String contrasena) {
        String nombre = Validador.limpiar(nombreUsuario);
        if (nombre.isEmpty() || contrasena == null || contrasena.isEmpty()) {
            throw new ValidacionException("Escriba su usuario y contraseña.");
        }
        Usuario u = dao.buscarPorNombre(nombre).orElse(null);
        if (u == null || !Contrasenas.verificar(contrasena, u.getSalt(), u.getHashContrasena())) {
            throw new ValidacionException("Usuario o contraseña incorrectos.");
        }
        if (u.getEstado() != EstadoUsuario.ACTIVO) {
            throw new ValidacionException("La cuenta está inactiva. Contacte a Servicios Escolares.");
        }
        if (u.esTutor() && u.getIdTutor() == null) {
            throw new ValidacionException("La cuenta de tutor no está vinculada a un tutor registrado.");
        }
        SesionActiva.iniciar(u);
        return u;
    }

    public void cerrarSesion() {
        SesionActiva.cerrar();
    }

    /** El usuario en sesión cambia su propia contraseña. */
    public void cambiarMiContrasena(String actual, String nueva, String confirmacion) {
        Usuario yo = SesionActiva.getUsuario();
        if (yo == null) {
            throw new AccesoDenegadoException("No hay una sesión iniciada.");
        }
        Usuario guardado = dao.buscarPorId(yo.getIdUsuario())
                .orElseThrow(() -> new ValidacionException("El usuario ya no existe."));
        if (!Contrasenas.verificar(actual, guardado.getSalt(), guardado.getHashContrasena())) {
            throw new ValidacionException("La contraseña actual no es correcta.");
        }
        Validador.contrasenaNueva(nueva, confirmacion);
        if (nueva.equals(actual)) {
            throw new ValidacionException("La nueva contraseña debe ser distinta de la actual.");
        }
        guardarContrasena(yo.getIdUsuario(), nueva);
    }

    // ---------------------- Administración (Servicios Escolares) ----------------------

    public List<Usuario> listar(String filtro) {
        Permisos.requerir(Permiso.ADMINISTRAR_USUARIOS);
        return dao.listar(filtro);
    }

    public int crear(String nombreUsuario, String contrasena, String confirmacion, Rol rol, Integer idTutor) {
        Permisos.requerir(Permiso.ADMINISTRAR_USUARIOS);
        Usuario u = new Usuario();
        u.setNombreUsuario(Validador.nombreUsuario(nombreUsuario));
        u.setRol(Validador.noNulo(rol, "Rol"));
        u.setIdTutor(validarTutor(rol, idTutor, 0));
        Validador.contrasenaNueva(contrasena, confirmacion);
        if (dao.existeNombre(u.getNombreUsuario(), 0)) {
            throw new ValidacionException("El nombre de usuario \"" + u.getNombreUsuario() + "\" ya está en uso.");
        }
        String salt = Contrasenas.generarSalt();
        u.setSalt(salt);
        u.setHashContrasena(Contrasenas.hash(salt, contrasena));
        u.setEstado(EstadoUsuario.ACTIVO);
        return dao.insertar(u);
    }

    /** Modifica nombre de usuario, rol y tutor vinculado. */
    public void actualizar(int idUsuario, String nombreUsuario, Rol rol, Integer idTutor) {
        Permisos.requerir(Permiso.ADMINISTRAR_USUARIOS);
        Usuario actual = dao.buscarPorId(idUsuario)
                .orElseThrow(() -> new ValidacionException("El usuario no existe."));
        Validador.noNulo(rol, "Rol");
        boolean soyYo = idUsuario == SesionActiva.getUsuario().getIdUsuario();
        if (soyYo && rol != actual.getRol()) {
            throw new ValidacionException("No puede cambiar el rol de su propia cuenta.");
        }
        if (actual.getRol() == Rol.SERVICIOS_ESCOLARES && rol != Rol.SERVICIOS_ESCOLARES
                && actual.getEstado() == EstadoUsuario.ACTIVO
                && dao.contarActivosPorRol(Rol.SERVICIOS_ESCOLARES) <= 1) {
            throw new ValidacionException("Debe existir al menos una cuenta activa de Servicios Escolares.");
        }
        actual.setNombreUsuario(Validador.nombreUsuario(nombreUsuario));
        if (dao.existeNombre(actual.getNombreUsuario(), idUsuario)) {
            throw new ValidacionException("El nombre de usuario \"" + actual.getNombreUsuario() + "\" ya está en uso.");
        }
        actual.setRol(rol);
        actual.setIdTutor(validarTutor(rol, idTutor, idUsuario));
        dao.actualizar(actual);
    }

    public void restablecerContrasena(int idUsuario, String nueva, String confirmacion) {
        Permisos.requerir(Permiso.ADMINISTRAR_USUARIOS);
        dao.buscarPorId(idUsuario).orElseThrow(() -> new ValidacionException("El usuario no existe."));
        Validador.contrasenaNueva(nueva, confirmacion);
        guardarContrasena(idUsuario, nueva);
    }

    public void cambiarEstado(int idUsuario, EstadoUsuario estado) {
        Permisos.requerir(Permiso.ADMINISTRAR_USUARIOS);
        Usuario u = dao.buscarPorId(idUsuario)
                .orElseThrow(() -> new ValidacionException("El usuario no existe."));
        if (u.getEstado() == estado) {
            return;
        }
        if (estado == EstadoUsuario.INACTIVO) {
            if (idUsuario == SesionActiva.getUsuario().getIdUsuario()) {
                throw new ValidacionException("No puede desactivar su propia cuenta.");
            }
            if (u.getRol() == Rol.SERVICIOS_ESCOLARES && dao.contarActivosPorRol(Rol.SERVICIOS_ESCOLARES) <= 1) {
                throw new ValidacionException("Debe existir al menos una cuenta activa de Servicios Escolares.");
            }
        }
        dao.cambiarEstado(idUsuario, estado);
    }

    private Integer validarTutor(Rol rol, Integer idTutor, int idUsuario) {
        if (rol != Rol.TUTOR) {
            return null;
        }
        Validador.noNulo(idTutor, "Tutor vinculado");
        if (tutorDAO.buscarPorId(idTutor).isEmpty()) {
            throw new ValidacionException("El tutor seleccionado no existe.");
        }
        if (dao.tutorTieneCuenta(idTutor, idUsuario)) {
            throw new ValidacionException("Ese tutor ya tiene una cuenta de usuario.");
        }
        return idTutor;
    }

    private void guardarContrasena(int idUsuario, String contrasena) {
        String salt = Contrasenas.generarSalt();
        dao.cambiarContrasena(idUsuario, Contrasenas.hash(salt, contrasena), salt);
    }
}
