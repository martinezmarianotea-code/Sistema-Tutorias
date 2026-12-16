package mx.edu.tutorias.vista.dialogos;

import java.awt.Component;
import javax.swing.JLabel;
import javax.swing.JPasswordField;
import mx.edu.tutorias.modelo.Usuario;
import mx.edu.tutorias.servicio.UsuarioServicio;
import mx.edu.tutorias.vista.componentes.DialogoFormulario;
import mx.edu.tutorias.vista.componentes.Formulario;

/** Servicios Escolares asigna una nueva contraseña a una cuenta. */
public class RestablecerContrasenaDialog extends DialogoFormulario {

    private final JPasswordField txtNueva = new JPasswordField(20);
    private final JPasswordField txtConfirmar = new JPasswordField(20);
    private final UsuarioServicio servicio = new UsuarioServicio();
    private final Usuario usuario;

    public RestablecerContrasenaDialog(Component padre, Usuario usuario) {
        super(padre, "Restablecer contraseña", "Restablecer");
        this.usuario = usuario;
        txtNueva.putClientProperty("JTextField.showRevealButton", true);
        txtConfirmar.putClientProperty("JTextField.showRevealButton", true);
        setFormulario(new Formulario()
                .campo("Usuario", false, new JLabel(usuario.getNombreUsuario()))
                .campo("Nueva contraseña", true, txtNueva)
                .campo("Confirmar", true, txtConfirmar)
                .completo(Formulario.nota("Comunique la nueva contraseña al usuario; podrá cambiarla al ingresar.")));
    }

    @Override
    protected void guardar() {
        servicio.restablecerContrasena(usuario.getIdUsuario(),
                new String(txtNueva.getPassword()), new String(txtConfirmar.getPassword()));
    }
}
