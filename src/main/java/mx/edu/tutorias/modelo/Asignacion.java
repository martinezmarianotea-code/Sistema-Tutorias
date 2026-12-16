package mx.edu.tutorias.modelo;

import java.time.LocalDate;

/**
 * Tabla ASIGNACION: relaciona un estudiante con su tutor.
 * Los campos nombreEstudiante y nombreTutor son de solo lectura
 * y se llenan con un JOIN al consultar.
 */
public class Asignacion {

    private int idAsignacion;
    private String numControl;
    private int idTutor;
    private LocalDate fechaAsignacion;
    private EstadoAsignacion estado = EstadoAsignacion.ACTIVA;

    private String nombreEstudiante;
    private String nombreTutor;
    private String grupoEstudiante;

    public int getIdAsignacion() { return idAsignacion; }
    public void setIdAsignacion(int idAsignacion) { this.idAsignacion = idAsignacion; }
    public String getNumControl() { return numControl; }
    public void setNumControl(String numControl) { this.numControl = numControl; }
    public int getIdTutor() { return idTutor; }
    public void setIdTutor(int idTutor) { this.idTutor = idTutor; }
    public LocalDate getFechaAsignacion() { return fechaAsignacion; }
    public void setFechaAsignacion(LocalDate fechaAsignacion) { this.fechaAsignacion = fechaAsignacion; }
    public EstadoAsignacion getEstado() { return estado; }
    public void setEstado(EstadoAsignacion estado) { this.estado = estado; }
    public String getNombreEstudiante() { return nombreEstudiante; }
    public void setNombreEstudiante(String nombreEstudiante) { this.nombreEstudiante = nombreEstudiante; }
    public String getNombreTutor() { return nombreTutor; }
    public void setNombreTutor(String nombreTutor) { this.nombreTutor = nombreTutor; }
    public String getGrupoEstudiante() { return grupoEstudiante; }
    public void setGrupoEstudiante(String grupoEstudiante) { this.grupoEstudiante = grupoEstudiante; }

    @Override
    public String toString() {
        return numControl + " - " + nombreEstudiante;
    }
}
