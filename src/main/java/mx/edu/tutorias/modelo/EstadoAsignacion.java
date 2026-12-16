package mx.edu.tutorias.modelo;

/** Estados posibles de una asignación tutor-estudiante. */
public enum EstadoAsignacion {
    ACTIVA("Activa"),
    INACTIVA("Inactiva"),
    FINALIZADA("Finalizada");

    private final String etiqueta;

    EstadoAsignacion(String etiqueta) {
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
