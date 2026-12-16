package mx.edu.tutorias.modelo;

/** Estados de una sesión de tutoría. */
public enum EstadoSesion {
    PENDIENTE("Pendiente"),
    REALIZADA("Realizada"),
    CANCELADA("Cancelada");

    private final String etiqueta;

    EstadoSesion(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
