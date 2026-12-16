package mx.edu.tutorias.modelo;

/** Roles de acceso al sistema (columna usuario.rol). */
public enum Rol {
    DIRECTOR("Director"),
    COORDINADOR("Coordinador de Tutorías"),
    SERVICIOS_ESCOLARES("Servicios Escolares"),
    TUTOR("Tutor");

    private final String etiqueta;

    Rol(String etiqueta) {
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
