package mx.edu.tutorias.vista;

/** Permite a un módulo abrir otro módulo de la ventana principal. */
public interface Navegador {

    /** Abre el historial de tutorías del estudiante indicado. */
    void abrirHistorial(String numControl);
}
