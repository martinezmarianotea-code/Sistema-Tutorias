package mx.edu.tutorias.vista.dialogos;

import java.awt.Component;
import java.util.List;
import javax.swing.JComboBox;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import mx.edu.tutorias.modelo.Rol;
import mx.edu.tutorias.modelo.Tutor;
import mx.edu.tutorias.modelo.Usuario;
import mx.edu.tutorias.servicio.TutorServicio;
import mx.edu.tutorias.servicio.UsuarioServicio;
import mx.edu.tutorias.vista.componentes.DialogoFormulario;
import mx.edu.tutorias.vista.componentes.Formulario;

/** Alta y modificación de cuentas de usuario. */
public class UsuarioDialog extends DialogoFormulario {

    private final JTextField txtUsuario = new JTextField(20);
    private final JComboBox<Rol> cbRol = new JComboBox<>(Rol.values());
    private final JComboBox<Tutor> cbTutor = new JComboBox<>();
    private final JPasswordField txtContrasena = new JPasswordField(20);
    private final JPasswordField txtConfirmar = new JPasswordField(20);

    private final UsuarioServicio servicio = new UsuarioServicio();
    private final Usuario original;

    /** @param usuario null para crear una cuenta nueva */
    public UsuarioDialog(Component padre, Usuario usuario) {
        super(padre, usuario == null ? "Nueva cuenta de usuario" : "Modificar cuenta",
                usuario == null ? "Crear cuenta" : "Guardar cambios");
        this.original = usuario;

        List<Tutor> disponibles = new TutorServicio().listarSinCuenta();
        if (usuario != null && usuario.getIdTutor() != null) {
            Tutor actual = new Tutor();
            actual.setIdTutor(usuario.getIdTutor());
            String[] partes = usuario.getNombreTutor() == null ? new String[] {"", ""} : usuario.getNombreTutor().split(" ", 2);
            actual.setNombre(partes[0]);
            actual.setApellidos(partes.length > 1 ? partes[1] : "");
            actual.setEspecialidad("vinculado");
            cbTutor.addItem(actual);
        }
        disponibles.forEach(cbTutor::addItem);
        cbTutor.setSelectedIndex(-1);

        txtContrasena.putClientProperty("JTextField.showRevealButton", true);
        txtConfirmar.putClientProperty("JTextField.showRevealButton", true);

        if (usuario != null) {
            txtUsuario.setText(usuario.getNombreUsuario());
            cbRol.setSelectedItem(usuario.getRol());
            if (usuario.getIdTutor() != null) {
                cbTutor.setSelectedIndex(0);
            }
        } else {
            cbRol.setSelectedItem(Rol.TUTOR);
        }
        cbRol.addActionListener(e -> cbTutor.setEnabled(cbRol.getSelectedItem() == Rol.TUTOR));
        cbTutor.setEnabled(cbRol.getSelectedItem() == Rol.TUTOR);

        Formulario f = new Formulario()
                .campo("Nombre de usuario", true, txtUsuario)
                .campo("Rol", true, cbRol)
                .campo("Tutor vinculado", false, cbTutor);
        if (usuario == null) {
            f.campo("Contraseña", true, txtContrasena)
             .campo("Confirmar contraseña", true, txtConfirmar);
        }
        f.completo(Formulario.nota("El tutor vinculado solo aplica al rol Tutor; se listan los tutores sin cuenta."));
        setFormulario(f);
    }

    @Override
    protected void guardar() {
        Rol rol = (Rol) cbRol.getSelectedItem();
        Tutor tutor = (Tutor) cbTutor.getSelectedItem();
        Integer idTutor = rol == Rol.TUTOR && tutor != null ? tutor.getIdTutor() : null;
        if (original == null) {
            servicio.crear(txtUsuario.getText(), new String(txtContrasena.getPassword()),
                    new String(txtConfirmar.getPassword()), rol, idTutor);
        } else {
            servicio.actualizar(original.getIdUsuario(), txtUsuario.getText(), rol, idTutor);
        }
    }
}
