package mx.edu.tutorias.servicio;

/** Dato capturado que no cumple una regla; el mensaje se muestra al usuario. */
public class ValidacionException extends RuntimeException {

    public ValidacionException(String mensaje) {
        super(mensaje);
    }
}
