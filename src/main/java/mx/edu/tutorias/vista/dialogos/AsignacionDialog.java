package mx.edu.tutorias.vista.dialogos;

import java.awt.BorderLayout;
import java.awt.Component;
import java.util.List;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JTextField;
import mx.edu.tutorias.modelo.Asignacion;
import mx.edu.tutorias.modelo.Estudiante;
import mx.edu.tutorias.modelo.Tutor;
import mx.edu.tutorias.servicio.AsignacionServicio;
import mx.edu.tutorias.servicio.EstudianteServicio;
import mx.edu.tutorias.servicio.TutorServicio;
import mx.edu.tutorias.vista.componentes.Botones;
import mx.edu.tutorias.vista.componentes.CampoFecha;
import mx.edu.tutorias.vista.componentes.DialogoFormulario;
import mx.edu.tutorias.vista.componentes.Formulario;

/** Registro y modificación de una asignación tutor-estudiante. */
public class AsignacionDialog extends DialogoFormulario {

    private final JTextField txtEstudiante = new JTextField(26);
    private final JComboBox<Tutor> cbTutor = new JComboBox<>();
    private final CampoFecha fecha = new CampoFecha();

    private final AsignacionServicio servicio = new AsignacionServicio();
    private final EstudianteServicio estudianteServicio = new EstudianteServicio();
    private final Asignacion original;
    private String numControl;

    /** @param asignacion null para registrar una nueva */
    public AsignacionDialog(Component padre, Asignacion asignacion) {
        super(padre, asignacion == null ? "Nueva asignación" : "Modificar asignación",
                asignacion == null ? "Asignar tutor" : "Guardar cambios");
        this.original = asignacion;

        txtEstudiante.setEditable(false);
        txtEstudiante.setBackground(FONDO_LECTURA);
        txtEstudiante.putClientProperty("JTextField.placeholderText", "Seleccione un estudiante…");
        JPanel pEstudiante = new JPanel(new BorderLayout(6, 0));
        pEstudiante.setOpaque(false);
        pEstudiante.add(txtEstudiante, BorderLayout.CENTER);
        pEstudiante.add(Botones.secundario("Buscar…", "buscar", e -> elegirEstudiante()), BorderLayout.EAST);

        List<Tutor> tutores = new TutorServicio().listarParaAsignar();
        tutores.forEach(cbTutor::addItem);
        cbTutor.setSelectedIndex(-1);

        if (asignacion != null) {
            numControl = asignacion.getNumControl();
            txtEstudiante.setText(asignacion.getNumControl() + " - " + asignacion.getNombreEstudiante());
            tutores.stream().filter(t -> t.getIdTutor() == asignacion.getIdTutor()).findFirst()
                    .ifPresent(cbTutor::setSelectedItem);
            fecha.setFecha(asignacion.getFechaAsignacion());
        }

        Formulario f = new Formulario()
                .campo("Estudiante", true, pEstudiante)
                .campo("Tutor responsable", true, cbTutor)
                .campo("Fecha de asignación", true, fecha);
        f.completo(Formulario.nota(asignacion == null
                ? "Solo se listan estudiantes que no tienen un tutor activo. La asignación se registra como Activa."
                : "Si la asignación ya tiene sesiones, no se puede cambiar el estudiante ni el tutor."));
        setFormulario(f);
    }

    private void elegirEstudiante() {
        SelectorEstudianteDialog sel = new SelectorEstudianteDialog(this,
                original == null ? "Estudiantes sin tutor asignado" : "Seleccionar estudiante",
                texto -> original == null ? estudianteServicio.listarSinTutor(texto) : estudianteServicio.listar(texto));
        sel.elegir(true).ifPresent((Estudiante e) -> {
            numControl = e.getNumControl();
            txtEstudiante.setText(e.toString());
        });
    }

    @Override
    protected void guardar() {
        Tutor tutor = (Tutor) cbTutor.getSelectedItem();
        if (numControl == null) {
            throw new mx.edu.tutorias.servicio.ValidacionException("Seleccione el estudiante.");
        }
        if (original == null) {
            servicio.registrar(numControl, tutor == null ? null : tutor.getIdTutor(), fecha.getFecha());
        } else {
            if (tutor == null) {
                throw new mx.edu.tutorias.servicio.ValidacionException("Seleccione el tutor responsable.");
            }
            Asignacion a = new Asignacion();
            a.setIdAsignacion(original.getIdAsignacion());
            a.setNumControl(numControl);
            a.setIdTutor(tutor.getIdTutor());
            a.setFechaAsignacion(fecha.getFecha());
            servicio.actualizar(a);
        }
    }
}
