package mx.edu.tutorias.vista.dialogos;

import java.awt.Component;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import mx.edu.tutorias.modelo.Estudiante;
import mx.edu.tutorias.servicio.EstudianteServicio;
import mx.edu.tutorias.vista.componentes.DialogoFormulario;
import mx.edu.tutorias.vista.componentes.Formulario;

/** Registro y modificación de un estudiante. */
public class EstudianteDialog extends DialogoFormulario {

    private final JTextField txtNumControl = new JTextField(20);
    private final JTextField txtNombre = new JTextField(20);
    private final JTextField txtApellidos = new JTextField(20);
    private final JSpinner spSemestre = new JSpinner(new SpinnerNumberModel(1,
            EstudianteServicio.SEMESTRE_MIN, EstudianteServicio.SEMESTRE_MAX, 1));
    private final JTextField txtGrupo = new JTextField(6);
    private final JTextField txtTelefono = new JTextField(12);

    private final EstudianteServicio servicio = new EstudianteServicio();
    private final boolean esNuevo;

    /** @param estudiante null para registrar uno nuevo */
    public EstudianteDialog(Component padre, Estudiante estudiante) {
        super(padre, estudiante == null ? "Registrar estudiante" : "Modificar estudiante",
                estudiante == null ? "Registrar" : "Guardar cambios");
        esNuevo = estudiante == null;
        txtNumControl.putClientProperty("JTextField.placeholderText", "Ej. 25001");
        txtTelefono.putClientProperty("JTextField.placeholderText", "10 dígitos");

        if (!esNuevo) {
            txtNumControl.setText(estudiante.getNumControl());
            txtNumControl.setEditable(false);
            txtNumControl.setBackground(FONDO_LECTURA);
            txtNombre.setText(estudiante.getNombre());
            txtApellidos.setText(estudiante.getApellidos());
            spSemestre.setValue(estudiante.getSemestre());
            txtGrupo.setText(estudiante.getGrupo());
            txtTelefono.setText(estudiante.getTelefono());
        }

        Formulario f = new Formulario()
                .campo("Número de control", true, txtNumControl)
                .campo("Nombre(s)", true, txtNombre)
                .campo("Apellidos", true, txtApellidos)
                .campo("Semestre", true, spSemestre)
                .campo("Grupo", true, txtGrupo)
                .campo("Teléfono", true, txtTelefono);
        if (!esNuevo) {
            f.completo(Formulario.nota("El número de control es la clave del estudiante y no puede modificarse."));
        }
        setFormulario(f);
    }

    @Override
    protected void guardar() {
        Estudiante e = new Estudiante(txtNumControl.getText(), txtNombre.getText(), txtApellidos.getText(),
                (Integer) spSemestre.getValue(), txtGrupo.getText(), txtTelefono.getText());
        if (esNuevo) {
            servicio.registrar(e);
        } else {
            servicio.actualizar(e);
        }
    }
}
