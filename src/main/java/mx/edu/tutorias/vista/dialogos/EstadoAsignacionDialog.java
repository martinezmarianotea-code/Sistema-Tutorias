package mx.edu.tutorias.vista.dialogos;

import java.awt.Component;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import mx.edu.tutorias.modelo.Asignacion;
import mx.edu.tutorias.modelo.EstadoAsignacion;
import mx.edu.tutorias.servicio.AsignacionServicio;
import mx.edu.tutorias.vista.componentes.DialogoFormulario;
import mx.edu.tutorias.vista.componentes.Formulario;

/** Cambio de estado de una asignación (Activa / Inactiva / Finalizada). */
public class EstadoAsignacionDialog extends DialogoFormulario {

    private final JComboBox<EstadoAsignacion> cbEstado = new JComboBox<>();
    private final JCheckBox chkCancelar = new JCheckBox();
    private final AsignacionServicio servicio = new AsignacionServicio();
    private final Asignacion asignacion;
    private final int pendientes;

    public EstadoAsignacionDialog(Component padre, Asignacion asignacion) {
        super(padre, "Cambiar estado de la asignación", "Cambiar estado");
        this.asignacion = asignacion;
        this.pendientes = servicio.sesionesPendientes(asignacion.getIdAsignacion());

        for (EstadoAsignacion e : EstadoAsignacion.values()) {
            if (e != asignacion.getEstado()) {
                cbEstado.addItem(e);
            }
        }
        chkCancelar.setText("Cancelar las " + pendientes + " sesiones pendientes de esta asignación");
        chkCancelar.setSelected(true);
        cbEstado.addActionListener(e -> actualizarOpcion());

        setFormulario(new Formulario()
                .campo("Estudiante", false, new JLabel(asignacion.getNumControl() + " - " + asignacion.getNombreEstudiante()))
                .campo("Tutor", false, new JLabel(asignacion.getNombreTutor()))
                .campo("Estado actual", false, new JLabel(asignacion.getEstado().getEtiqueta()))
                .campo("Nuevo estado", true, cbEstado)
                .completo(chkCancelar)
                .completo(Formulario.nota("Activa: el tutor atiende al estudiante. Inactiva: suspendida temporalmente. "
                        + "Finalizada: la tutoría concluyó.")));
        actualizarOpcion();
    }

    private void actualizarOpcion() {
        chkCancelar.setVisible(pendientes > 0 && cbEstado.getSelectedItem() != EstadoAsignacion.ACTIVA);
    }

    @Override
    protected void guardar() {
        servicio.cambiarEstado(asignacion.getIdAsignacion(), (EstadoAsignacion) cbEstado.getSelectedItem(),
                chkCancelar.isVisible() && chkCancelar.isSelected());
    }
}
