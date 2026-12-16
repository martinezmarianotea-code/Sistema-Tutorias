package mx.edu.tutorias.vista.dialogos;

import java.awt.Component;
import java.awt.Dimension;
import java.util.List;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JTextArea;
import mx.edu.tutorias.modelo.Seguimiento;
import mx.edu.tutorias.modelo.Sesion;
import mx.edu.tutorias.servicio.SeguimientoServicio;
import mx.edu.tutorias.servicio.SesionServicio;
import mx.edu.tutorias.servicio.ValidacionException;
import mx.edu.tutorias.vista.componentes.DialogoFormulario;
import mx.edu.tutorias.util.Formatos;
import mx.edu.tutorias.vista.componentes.Formulario;

/**
 * Registro, modificación o consulta (solo lectura) del seguimiento de una sesión:
 * observaciones, acuerdos, avances y si el estudiante requiere atención adicional.
 */
public class SeguimientoDialog extends DialogoFormulario {

    public enum Modo { NUEVO, EDITAR, CONSULTAR }

    private final JComboBox<Sesion> cbSesion = new JComboBox<>();
    private final JTextArea txtObservaciones = new JTextArea();
    private final JTextArea txtAcuerdos = new JTextArea();
    private final JTextArea txtAvances = new JTextArea();
    private final JCheckBox chkAtencion = new JCheckBox("El estudiante requiere atención adicional");

    private final SeguimientoServicio servicio = new SeguimientoServicio();
    private final Modo modo;
    private final Seguimiento original;

    /**
     * @param seguimiento  registro existente (EDITAR/CONSULTAR) o null (NUEVO)
     * @param idSesion     sesión preseleccionada al crear (0 = elegir)
     */
    public SeguimientoDialog(Component padre, Modo modo, Seguimiento seguimiento, int idSesion) {
        super(padre, switch (modo) {
            case NUEVO -> "Registrar seguimiento";
            case EDITAR -> "Modificar seguimiento";
            case CONSULTAR -> "Detalle del seguimiento";
        }, modo == Modo.NUEVO ? "Registrar" : "Guardar cambios");
        this.modo = modo;
        this.original = seguimiento;

        Formulario f = new Formulario();
        if (modo == Modo.NUEVO) {
            List<Sesion> sesiones = new SesionServicio().listarRealizadasDelTutor();
            sesiones.forEach(cbSesion::addItem);
            cbSesion.setSelectedIndex(-1);
            sesiones.stream().filter(s -> s.getIdSesion() == idSesion).findFirst().ifPresent(cbSesion::setSelectedItem);
            cbSesion.setRenderer(new DefaultListCellRenderer() {
                @Override
                public Component getListCellRendererComponent(JList<?> l, Object v, int i, boolean s, boolean f) {
                    super.getListCellRendererComponent(l, v, i, s, f);
                    if (v instanceof Sesion ses) {
                        setText(Formatos.fecha(ses.getFecha()) + "  ·  " + ses.getNombreEstudiante() + "  ·  " + ses.getTema());
                    }
                    return this;
                }
            });
            cbSesion.setPreferredSize(new Dimension(420, cbSesion.getPreferredSize().height));
            f.campo("Sesión realizada", true, cbSesion);
        } else {
            f.campo("Estudiante", false, new JLabel(seguimiento.getNumControl() + " - " + seguimiento.getNombreEstudiante()));
            f.campo("Sesión", false, new JLabel(Formatos.fecha(seguimiento.getFechaSesion()) + " · " + seguimiento.getTemaSesion()));
            f.campo("Tutor", false, new JLabel(seguimiento.getNombreTutor()));
            txtObservaciones.setText(seguimiento.getObservaciones());
            txtAcuerdos.setText(seguimiento.getAcuerdos());
            txtAvances.setText(seguimiento.getAvances());
            chkAtencion.setSelected(seguimiento.isRequiereAtencion());
        }
        boolean editable = modo != Modo.CONSULTAR;
        f.campo("Observaciones", editable, Formulario.areaTexto(txtObservaciones, 4))
         .campo("Acuerdos", editable, Formulario.areaTexto(txtAcuerdos, 3))
         .campo("Avances", editable, Formulario.areaTexto(txtAvances, 3))
         .completo(chkAtencion);

        if (modo == Modo.CONSULTAR) {
            for (JTextArea a : new JTextArea[] {txtObservaciones, txtAcuerdos, txtAvances}) {
                a.setEditable(false);
                a.setBackground(FONDO_LECTURA);
            }
            chkAtencion.setEnabled(false);
            f.completo(Formulario.nota("Registrado el " + Formatos.fechaHora(seguimiento.getFechaRegistro())));
            modoConsulta();
        }
        setFormulario(f);
    }

    @Override
    protected void guardar() {
        if (modo == Modo.CONSULTAR) {
            return;
        }
        Seguimiento sg = new Seguimiento();
        sg.setObservaciones(txtObservaciones.getText());
        sg.setAcuerdos(txtAcuerdos.getText());
        sg.setAvances(txtAvances.getText());
        sg.setRequiereAtencion(chkAtencion.isSelected());
        if (modo == Modo.NUEVO) {
            Sesion s = (Sesion) cbSesion.getSelectedItem();
            if (s == null) {
                throw new ValidacionException("Seleccione la sesión realizada.");
            }
            sg.setIdSesion(s.getIdSesion());
            servicio.registrar(sg);
        } else {
            sg.setIdSeguimiento(original.getIdSeguimiento());
            servicio.actualizar(sg);
        }
    }
}
