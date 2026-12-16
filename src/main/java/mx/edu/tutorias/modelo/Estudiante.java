package mx.edu.tutorias.modelo;

/** Tabla ESTUDIANTE. La clave primaria es el número de control. */
public class Estudiante {

    private String numControl;
    private String nombre;
    private String apellidos;
    private int semestre;
    private String grupo;
    private String telefono;

    public Estudiante() {
    }

    public Estudiante(String numControl, String nombre, String apellidos, int semestre,
                      String grupo, String telefono) {
        this.numControl = numControl;
        this.nombre = nombre;
        this.apellidos = apellidos;
        this.semestre = semestre;
        this.grupo = grupo;
        this.telefono = telefono;
    }

    public String getNombreCompleto() {
        return nombre + " " + apellidos;
    }

    public String getNumControl() { return numControl; }
    public void setNumControl(String numControl) { this.numControl = numControl; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getApellidos() { return apellidos; }
    public void setApellidos(String apellidos) { this.apellidos = apellidos; }
    public int getSemestre() { return semestre; }
    public void setSemestre(int semestre) { this.semestre = semestre; }
    public String getGrupo() { return grupo; }
    public void setGrupo(String grupo) { this.grupo = grupo; }
    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    @Override
    public String toString() {
        return numControl + " - " + getNombreCompleto();
    }
}
