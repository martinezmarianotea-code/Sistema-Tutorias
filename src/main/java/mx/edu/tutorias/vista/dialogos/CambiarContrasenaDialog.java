package mx.edu.tutorias.vista.dialogos;

import java.awt.Component;
import javax.swing.JPasswordField;
import mx.edu.tutorias.servicio.UsuarioServicio;
import mx.edu.tutorias.vista.componentes.DialogoFormulario;
import mx.edu.tutorias.vista.componentes.Formulario;

/** El usuario en sesión cambia su propia contraseña. */
public class CambiarContrasenaDialog extends DialogoFormulario {

    private final JPasswordField txtActual = new JPasswordField(20);
    private final JPasswordField txtNueva = new JPasswordField(20);
    private final JPasswordField txtConfirmar = new JPasswordField(20);
    private final UsuarioServicio servicio = new UsuarioServicio();

    public CambiarContrasenaDialog(Component padre) {
        super(padre, "Cambiar mi contraseña", "Cambiar contraseña");
        for (JPasswordField p : new JPasswordField[] {txtActual, txtNueva, txtConfirmar}) {
            p.putClientProperty("JTextField.showRevealButton", true);
        }
        setFormulario(new Formulario()
                .campo("Contraseña actual", true, txtActual)
                .campo("Nueva contraseña", true, txtNueva)
                .campo("Confirmar nueva", true, txtConfirmar)
                .completo(Formulario.nota("Mínimo 6 caracteres.")));
    }

    @Override
    protected void guardar() {
        servicio.cambiarMiContrasena(new String(txtActual.getPassword()),
                new String(txtNueva.getPassword()), new String(txtConfirmar.getPassword()));
    }
}
