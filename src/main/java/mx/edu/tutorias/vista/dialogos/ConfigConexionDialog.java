package mx.edu.tutorias.vista.dialogos;

import java.awt.Component;
import java.awt.FlowLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import mx.edu.tutorias.config.ConexionBD;
import mx.edu.tutorias.config.ConfigBD;
import mx.edu.tutorias.config.InstaladorBD;
import mx.edu.tutorias.servicio.Validador;
import mx.edu.tutorias.vista.componentes.Acciones;
import mx.edu.tutorias.vista.componentes.Botones;
import mx.edu.tutorias.vista.componentes.DialogoFormulario;
import mx.edu.tutorias.vista.componentes.Formulario;
import mx.edu.tutorias.vista.componentes.Iconos;
import mx.edu.tutorias.vista.componentes.Mensajes;
import mx.edu.tutorias.vista.componentes.Tema;

/**
 * Configuración de la conexión a MySQL (se guarda en config.properties) y
 * creación de la base de datos desde el programa.
 */
public class ConfigConexionDialog extends DialogoFormulario {

    private final JTextField txtHost = new JTextField(20);
    private final JSpinner spPuerto = new JSpinner(new SpinnerNumberModel(3306, 1, 65535, 1));
    private final JTextField txtBase = new JTextField(20);
    private final JTextField txtUsuario = new JTextField(20);
    private final JPasswordField txtContrasena = new JPasswordField(20);
    private final JCheckBox chkDatosPrueba = new JCheckBox("Incluir datos de ejemplo");

    public ConfigConexionDialog(Component padre) {
        this(padre, null);
    }

    /** @param aviso texto opcional que explica por qué se abrió esta ventana (por ejemplo, un error) */
    public ConfigConexionDialog(Component padre, String aviso) {
        super(padre, "Conexión a la base de datos", "Guardar");
        ConfigBD c = ConexionBD.getConfig();
        txtHost.setText(c.getHost());
        spPuerto.setValue(c.getPuerto());
        spPuerto.setEditor(new JSpinner.NumberEditor(spPuerto, "#"));
        txtBase.setText(c.getBaseDatos());
        txtUsuario.setText(c.getUsuario());
        txtContrasena.setText(c.getContrasena());
        txtContrasena.putClientProperty("JTextField.showRevealButton", true);
        chkDatosPrueba.setOpaque(false);

        JButton probar = Botones.secundario("Probar conexión", "basedatos", e ->
                Acciones.intentar(this, () -> {
                    ConexionBD.probar(leer());
                    Mensajes.exito(this, "Conexión exitosa con la base de datos.");
                }));
        JButton crear = Botones.secundario("Crear base de datos", "nuevo", e -> crearBase());
        JButton incluido = Botones.secundario("Usar el MySQL incluido", "basedatos", e -> usarIncluido());
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        botones.setOpaque(false);
        botones.add(probar);
        botones.add(javax.swing.Box.createHorizontalStrut(8));
        botones.add(crear);
        botones.add(javax.swing.Box.createHorizontalStrut(8));
        botones.add(chkDatosPrueba);

        Formulario f = new Formulario();
        if (aviso != null) {
            JLabel l = new JLabel("<html><body style='width: 360px'>" + aviso + "</body></html>",
                    Iconos.get("alerta", 18, Tema.ADVERTENCIA), JLabel.LEFT);
            l.setForeground(Tema.ADVERTENCIA);
            f.completo(l);
        }
        f.campo("Servidor (host)", true, txtHost)
         .campo("Puerto", true, spPuerto)
         .campo("Base de datos", true, txtBase)
         .campo("Usuario MySQL", true, txtUsuario)
         .campo("Contraseña MySQL", false, txtContrasena)
         .completo(botones)
         .completo(Formulario.nota("<b>Primera vez:</b> escriba el usuario y la contraseña de MySQL "
                 + "y presione <b>Crear base de datos</b>. Los datos de conexión se guardan en config.properties."));
        if (mx.edu.tutorias.config.ServidorIntegrado.localizar().isPresent()) {
            f.completo(Formulario.nota("Este paquete trae su propio MySQL. Si guarda otro servidor aquí, se usará ese; "
                    + "para regresar al incluido presione el botón de abajo."));
            f.completo(incluido);
        }
        setFormulario(f);
    }

    /** Regresa al MySQL incluido con el programa (requiere reiniciar). */
    private void usarIncluido() {
        Acciones.intentar(this, () -> {
            ConfigBD c = ConfigBD.cargar();
            c.setExterno(false);
            c.guardar();
            Mensajes.exito(this, "Listo. Cierre y vuelva a abrir el programa para usar el MySQL incluido.");
            cerrarComoGuardado();
        });
    }

    private ConfigBD leer() {
        ConfigBD c = new ConfigBD(
                Validador.requerido(txtHost.getText(), "Servidor", 100),
                (Integer) spPuerto.getValue(),
                Validador.requerido(txtBase.getText(), "Base de datos", 64),
                Validador.requerido(txtUsuario.getText(), "Usuario MySQL", 64),
                new String(txtContrasena.getPassword()));
        c.setExterno(true);   // datos escritos a mano: el usuario eligió su propio servidor
        return c;
    }

    private void crearBase() {
        Acciones.intentar(this, () -> {
            ConfigBD c = leer();
            if (!Mensajes.confirmar(this, "Se creará la base de datos \"" + c.getBaseDatos() + "\" en "
                    + c.getHost() + ":" + c.getPuerto() + (chkDatosPrueba.isSelected() ? ", con datos de ejemplo" : "")
                    + ".\n¿Continuar?")) {
                return;
            }
            InstaladorBD.crear(c, chkDatosPrueba.isSelected());
            c.guardar();
            ConexionBD.configurar(c);
            Mensajes.exito(this, "Base de datos creada y conexión guardada.\n\n"
                    + "Cuentas iniciales:\n"
                    + "   admin / admin123  (Servicios Escolares)\n"
                    + "   coordinador / coord123\n"
                    + "   director / director123"
                    + (chkDatosPrueba.isSelected() ? "\n   Tutores de ejemplo: lgarcia, mlopez, jramirez, acruz / tutor123" : "")
                    + "\n\nCambie estas contraseñas después del primer acceso.");
            cerrarComoGuardado();
        });
    }

    @Override
    protected void guardar() throws Exception {
        ConfigBD nueva = leer();
        ConexionBD.probar(nueva);
        nueva.guardar();
        ConexionBD.configurar(nueva);
    }
}
