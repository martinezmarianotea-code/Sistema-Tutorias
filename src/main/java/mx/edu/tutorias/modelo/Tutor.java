package mx.edu.tutorias.modelo;

/** Tabla TUTOR. */
public class Tutor {

    private int idTutor;
    private String nombre;
    private String apellidos;
    private String telefono;
    private String correo;
    private String especialidad;

    public Tutor() {
    }

    public Tutor(int idTutor, String nombre, String apellidos, String telefono,
                 String correo, String especialidad) {
        this.idTutor = idTutor;
        this.nombre = nombre;
        this.apellidos = apellidos;
        this.telefono = telefono;
        this.correo = correo;
        this.especialidad = especialidad;
    }

    public String getNombreCompleto() {
        return nombre + " " + apellidos;
    }

    public int getIdTutor() { return idTutor; }
    public void setIdTutor(int idTutor) { this.idTutor = idTutor; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getApellidos() { return apellidos; }
    public void setApellidos(String apellidos) { this.apellidos = apellidos; }
    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }
    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }
    public String getEspecialidad() { return especialidad; }
    public void setEspecialidad(String especialidad) { this.especialidad = especialidad; }

    @Override
    public String toString() {
        return getNombreCompleto() + " (" + especialidad + ")";
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof Tutor && ((Tutor) o).idTutor == idTutor;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(idTutor);
    }
}
