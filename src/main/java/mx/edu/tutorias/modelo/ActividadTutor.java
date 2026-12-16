package mx.edu.tutorias.modelo;

/** Renglón del informe de actividad por tutor. */
public class ActividadTutor {

    private int idTutor;
    private String nombreTutor;
    private String especialidad;
    private int estudiantesAsignados;
    private int sesionesRealizadas;
    private int sesionesPendientes;
    private int sesionesCanceladas;
    private int seguimientos;

    public int getIdTutor() { return idTutor; }
    public void setIdTutor(int idTutor) { this.idTutor = idTutor; }
    public String getNombreTutor() { return nombreTutor; }
    public void setNombreTutor(String nombreTutor) { this.nombreTutor = nombreTutor; }
    public String getEspecialidad() { return especialidad; }
    public void setEspecialidad(String especialidad) { this.especialidad = especialidad; }
    public int getEstudiantesAsignados() { return estudiantesAsignados; }
    public void setEstudiantesAsignados(int estudiantesAsignados) { this.estudiantesAsignados = estudiantesAsignados; }
    public int getSesionesRealizadas() { return sesionesRealizadas; }
    public void setSesionesRealizadas(int sesionesRealizadas) { this.sesionesRealizadas = sesionesRealizadas; }
    public int getSesionesPendientes() { return sesionesPendientes; }
    public void setSesionesPendientes(int sesionesPendientes) { this.sesionesPendientes = sesionesPendientes; }
    public int getSesionesCanceladas() { return sesionesCanceladas; }
    public void setSesionesCanceladas(int sesionesCanceladas) { this.sesionesCanceladas = sesionesCanceladas; }
    public int getSeguimientos() { return seguimientos; }
    public void setSeguimientos(int seguimientos) { this.seguimientos = seguimientos; }
}
