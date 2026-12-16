package mx.edu.tutorias.vista.dialogos;

import java.awt.Component;
import javax.swing.JComboBox;
import javax.swing.JTextField;
import mx.edu.tutorias.modelo.Tutor;
import mx.edu.tutorias.servicio.TutorServicio;
import mx.edu.tutorias.vista.componentes.DialogoFormulario;
import mx.edu.tutorias.vista.componentes.Formulario;

/** Registro y modificación de un tutor. */
public class TutorDialog extends DialogoFormulario {

    private static final String[] ESPECIALIDADES = {
        "Matemáticas", "Español", "Inglés", "Ciencias (Biología)", "Ciencias (Física)",
        "Ciencias (Química)", "Historia", "Geografía", "Formación Cívica y Ética",
        "Orientación Educativa", "Educación Física", "Artes", "Tecnología"
    };

    private final JTextField txtId = new JTextField(8);
    private final JTextField txtNombre = new JTextField(20);
    private final JTextField txtApellidos = new JTextField(20);
    private final JTextField txtTelefono = new JTextField(12);
    private final JTextField txtCorreo = new JTextField(20);
    private final JComboBox<String> cbEspecialidad = new JComboBox<>(ESPECIALIDADES);

    private final TutorServicio servicio = new TutorServicio();
    private final Tutor original;

    /** @param tutor null para registrar uno nuevo */
    public TutorDialog(Component padre, Tutor tutor) {
        super(padre, tutor == null ? "Registrar tutor" : "Modificar tutor",
                tutor == null ? "Registrar" : "Guardar cambios");
        this.original = tutor;
        cbEspecialidad.setEditable(true);
        txtTelefono.putClientProperty("JTextField.placeholderText", "10 dígitos");
        txtCorreo.putClientProperty("JTextField.placeholderText", "nombre@escuela.edu.mx");
        txtId.setEditable(false);
        txtId.setBackground(FONDO_LECTURA);
        txtId.setText(tutor == null ? "(automático)" : String.valueOf(tutor.getIdTutor()));

        if (tutor != null) {
            txtNombre.setText(tutor.getNombre());
            txtApellidos.setText(tutor.getApellidos());
            txtTelefono.setText(tutor.getTelefono());
            txtCorreo.setText(tutor.getCorreo());
            cbEspecialidad.setSelectedItem(tutor.getEspecialidad());
        } else {
            cbEspecialidad.setSelectedIndex(-1);
        }

        setFormulario(new Formulario()
                .campo("ID del tutor", false, txtId)
                .campo("Nombre(s)", true, txtNombre)
                .campo("Apellidos", true, txtApellidos)
                .campo("Teléfono", true, txtTelefono)
                .campo("Correo", true, txtCorreo)
                .campo("Especialidad", true, cbEspecialidad)
                .completo(Formulario.nota("Puede elegir una especialidad de la lista o escribir otra.")));
    }

    @Override
    protected void guardar() {
        Object esp = cbEspecialidad.getEditor().getItem();
        Tutor t = new Tutor(original == null ? 0 : original.getIdTutor(), txtNombre.getText(), txtApellidos.getText(),
                txtTelefono.getText(), txtCorreo.getText(), esp == null ? "" : esp.toString());
        if (original == null) {
            servicio.registrar(t);
        } else {
            servicio.actualizar(t);
        }
    }
}
