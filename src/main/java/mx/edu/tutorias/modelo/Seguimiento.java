package mx.edu.tutorias.modelo;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Tabla SEGUIMIENTO. Los datos de sesión y estudiante se llenan con JOIN.
 */
public class Seguimiento {

    private int idSeguimiento;
    private int idSesion;
    private String observaciones;
    private String acuerdos;
    private String avances;
    private boolean requiereAtencion;
    private LocalDateTime fechaRegistro;

    private LocalDate fechaSesion;
    private String temaSesion;
    private String numControl;
    private String nombreEstudiante;
    private int idTutor;
    private String nombreTutor;

    public int getIdSeguimiento() { return idSeguimiento; }
    public void setIdSeguimiento(int idSeguimiento) { this.idSeguimiento = idSeguimiento; }
    public int getIdSesion() { return idSesion; }
    public void setIdSesion(int idSesion) { this.idSesion = idSesion; }
    public String getObservaciones() { return observaciones; }
    public void setObservaciones(String observaciones) { this.observaciones = observaciones; }
    public String getAcuerdos() { return acuerdos; }
    public void setAcuerdos(String acuerdos) { this.acuerdos = acuerdos; }
    public String getAvances() { return avances; }
    public void setAvances(String avances) { this.avances = avances; }
    public boolean isRequiereAtencion() { return requiereAtencion; }
    public void setRequiereAtencion(boolean requiereAtencion) { this.requiereAtencion = requiereAtencion; }
    public LocalDateTime getFechaRegistro() { return fechaRegistro; }
    public void setFechaRegistro(LocalDateTime fechaRegistro) { this.fechaRegistro = fechaRegistro; }
    public LocalDate getFechaSesion() { return fechaSesion; }
    public void setFechaSesion(LocalDate fechaSesion) { this.fechaSesion = fechaSesion; }
    public String getTemaSesion() { return temaSesion; }
    public void setTemaSesion(String temaSesion) { this.temaSesion = temaSesion; }
    public String getNumControl() { return numControl; }
    public void setNumControl(String numControl) { this.numControl = numControl; }
    public String getNombreEstudiante() { return nombreEstudiante; }
    public void setNombreEstudiante(String nombreEstudiante) { this.nombreEstudiante = nombreEstudiante; }
    public int getIdTutor() { return idTutor; }
    public void setIdTutor(int idTutor) { this.idTutor = idTutor; }
    public String getNombreTutor() { return nombreTutor; }
    public void setNombreTutor(String nombreTutor) { this.nombreTutor = nombreTutor; }
}
