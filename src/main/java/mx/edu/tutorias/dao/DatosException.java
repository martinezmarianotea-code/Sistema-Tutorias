package mx.edu.tutorias.dao;

import java.sql.SQLException;

/**
 * Error al acceder a la base de datos, con un mensaje entendible para el usuario.
 */
public class DatosException extends RuntimeException {

    public DatosException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }

    /** Traduce una SQLException a un mensaje claro según su código de error. */
    public static DatosException de(String operacion, SQLException e) {
        switch (e.getErrorCode()) {
            case 1062:
                return new DatosException("Ya existe un registro con esos datos (valor duplicado).", e);
            case 1451:
                return new DatosException("No se puede modificar: el registro está en uso por otros datos.", e);
            case 1452:
                return new DatosException("El registro relacionado no existe.", e);
            case 1406:
                return new DatosException("Uno de los campos excede la longitud permitida.", e);
            default:
                if (e.getSQLState() != null && e.getSQLState().startsWith("08")) {
                    return new DatosException("Se perdió la conexión con la base de datos.", e);
                }
                return new DatosException("Error al " + operacion + ": " + e.getMessage(), e);
        }
    }
}
