package mx.edu.tutorias.modelo;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Tabla SESION. Los campos de estudiante y tutor se llenan con JOIN.
 */
public class Sesion {

    private int idSesion;
    private int idAsignacion;
    private LocalDate fecha;
    private LocalTime hora;
    private String tema;
    private EstadoSesion estado = EstadoSesion.PENDIENTE;

    private String numControl;
    private String nombreEstudiante;
    private int idTutor;
    private String nombreTutor;
    private int totalSeguimientos;

    public int getIdSesion() { return idSesion; }
    public void setIdSesion(int idSesion) { this.idSesion = idSesion; }
    public int getIdAsignacion() { return idAsignacion; }
    public void setIdAsignacion(int idAsignacion) { this.idAsignacion = idAsignacion; }
    public LocalDate getFecha() { return fecha; }
    public void setFecha(LocalDate fecha) { this.fecha = fecha; }
    public LocalTime getHora() { return hora; }
    public void setHora(LocalTime hora) { this.hora = hora; }
    public String getTema() { return tema; }
    public void setTema(String tema) { this.tema = tema; }
    public EstadoSesion getEstado() { return estado; }
    public void setEstado(EstadoSesion estado) { this.estado = estado; }
    public String getNumControl() { return numControl; }
    public void setNumControl(String numControl) { this.numControl = numControl; }
    public String getNombreEstudiante() { return nombreEstudiante; }
    public void setNombreEstudiante(String nombreEstudiante) { this.nombreEstudiante = nombreEstudiante; }
    public int getIdTutor() { return idTutor; }
    public void setIdTutor(int idTutor) { this.idTutor = idTutor; }
    public String getNombreTutor() { return nombreTutor; }
    public void setNombreTutor(String nombreTutor) { this.nombreTutor = nombreTutor; }
    public int getTotalSeguimientos() { return totalSeguimientos; }
    public void setTotalSeguimientos(int totalSeguimientos) { this.totalSeguimientos = totalSeguimientos; }

    @Override
    public String toString() {
        return fecha + " " + hora + " - " + nombreEstudiante + " - " + tema;
    }
}
