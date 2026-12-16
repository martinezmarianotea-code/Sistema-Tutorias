package mx.edu.tutorias.servicio;

/** El usuario en sesión no tiene permiso para la operación solicitada. */
public class AccesoDenegadoException extends RuntimeException {

    public AccesoDenegadoException(String mensaje) {
        super(mensaje);
    }
}
