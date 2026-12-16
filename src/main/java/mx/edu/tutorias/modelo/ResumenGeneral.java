package mx.edu.tutorias.modelo;

/** Indicadores generales para el inicio y los informes. */
public class ResumenGeneral {

    private int estudiantes;
    private int tutores;
    private int asignacionesActivas;
    private int asignacionesTotales;
    private int sesionesRealizadas;
    private int sesionesPendientes;
    private int sesionesCanceladas;
    private int estudiantesConAtencion;
    private int seguimientos;

    public int getEstudiantes() { return estudiantes; }
    public void setEstudiantes(int estudiantes) { this.estudiantes = estudiantes; }
    public int getTutores() { return tutores; }
    public void setTutores(int tutores) { this.tutores = tutores; }
    public int getAsignacionesActivas() { return asignacionesActivas; }
    public void setAsignacionesActivas(int asignacionesActivas) { this.asignacionesActivas = asignacionesActivas; }
    public int getAsignacionesTotales() { return asignacionesTotales; }
    public void setAsignacionesTotales(int asignacionesTotales) { this.asignacionesTotales = asignacionesTotales; }
    public int getSesionesRealizadas() { return sesionesRealizadas; }
    public void setSesionesRealizadas(int sesionesRealizadas) { this.sesionesRealizadas = sesionesRealizadas; }
    public int getSesionesPendientes() { return sesionesPendientes; }
    public void setSesionesPendientes(int sesionesPendientes) { this.sesionesPendientes = sesionesPendientes; }
    public int getSesionesCanceladas() { return sesionesCanceladas; }
    public void setSesionesCanceladas(int sesionesCanceladas) { this.sesionesCanceladas = sesionesCanceladas; }
    public int getEstudiantesConAtencion() { return estudiantesConAtencion; }
    public void setEstudiantesConAtencion(int estudiantesConAtencion) { this.estudiantesConAtencion = estudiantesConAtencion; }
    public int getSeguimientos() { return seguimientos; }
    public void setSeguimientos(int seguimientos) { this.seguimientos = seguimientos; }
}
