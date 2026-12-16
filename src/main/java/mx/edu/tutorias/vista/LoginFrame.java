package mx.edu.tutorias.vista;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import mx.edu.tutorias.config.ConexionBD;
import mx.edu.tutorias.dao.DatosException;
import mx.edu.tutorias.servicio.UsuarioServicio;
import mx.edu.tutorias.servicio.ValidacionException;
import mx.edu.tutorias.vista.componentes.Acciones;
import mx.edu.tutorias.vista.componentes.Botones;
import mx.edu.tutorias.vista.componentes.Iconos;
import mx.edu.tutorias.vista.componentes.Tema;
import mx.edu.tutorias.vista.dialogos.ConfigConexionDialog;

/**
 * Módulo 1: inicio de sesión. Verifica las credenciales en la tabla USUARIO
 * y abre el menú principal correspondiente al rol.
 */
public class LoginFrame extends JFrame {

    private final JTextField txtUsuario = new JTextField(22);
    private final JPasswordField txtContrasena = new JPasswordField(22);
    private final JLabel lblError = new JLabel(" ");
    private final UsuarioServicio servicio = new UsuarioServicio();

    public LoginFrame() {
        super("Iniciar sesión — Sistema de Tutorías");
        setIconImages(Iconos.iconosVentana());
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);

        JPanel raiz = new JPanel(new BorderLayout());
        raiz.add(panelMarca(), BorderLayout.WEST);
        raiz.add(panelFormulario(), BorderLayout.CENTER);
        setContentPane(raiz);
        setSize(880, 540);
        setLocationRelativeTo(null);
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowOpened(java.awt.event.WindowEvent e) {
                revisarConexion();
            }
        });
    }

    /**
     * Al abrir el programa se verifica la conexión. Si falla (primera vez en una
     * computadora nueva, contraseña de MySQL distinta, base sin crear…), se abre
     * directamente la configuración con la explicación del problema.
     */
    private void revisarConexion() {
        new javax.swing.SwingWorker<DatosException, Void>() {
            @Override
            protected DatosException doInBackground() {
                try {
                    ConexionBD.probar(ConexionBD.getConfig());
                    return null;
                } catch (DatosException e) {
                    return e;
                }
            }

            @Override
            protected void done() {
                DatosException error;
                try {
                    error = get();
                } catch (Exception e) {
                    return;
                }
                if (error == null) {
                    txtUsuario.requestFocusInWindow();
                    return;
                }
                String aviso = ConexionBD.faltaBaseDatos(error)
                        ? "La base de datos todavía no existe. Revise los datos de MySQL y presione <b>Crear base de datos</b>."
                        : error.getMessage()
                          + "<br>Revise los datos (en especial la contraseña de MySQL) y presione <b>Guardar</b>.";
                if (new ConfigConexionDialog(LoginFrame.this, aviso).mostrar()) {
                    lblError.setText(" ");
                } else {
                    mostrarError(error.getMessage() + " Use \"Configurar conexión\".");
                }
            }
        }.execute();
    }

    private JPanel panelMarca() {
        JPanel p = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setPaint(new GradientPaint(0, 0, Tema.PRIMARIO, getWidth(), getHeight(), Tema.MENU_FONDO));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(new Color(255, 255, 255, 14));
                g2.fillOval(getWidth() - 180, -90, 320, 320);
                g2.fillOval(-120, getHeight() - 160, 280, 280);
                g2.dispose();
            }
        };
        p.setPreferredSize(new Dimension(380, 0));
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(BorderFactory.createEmptyBorder(56, 40, 40, 40));

        JLabel logo = new JLabel(Iconos.logoIcono(64));
        JLabel escuela = new JLabel("<html>ESCUELA SECUNDARIA GENERAL<br>SALINA CRUZ No. 3</html>");
        escuela.setFont(Tema.fuente(Font.BOLD, 12f));
        escuela.setForeground(new Color(0xBFD3EE));
        JLabel sistema = new JLabel("<html>Sistema de Gestión<br>y Control de Tutorías</html>");
        sistema.setFont(Tema.fuente(Font.BOLD, 26f));
        sistema.setForeground(Color.WHITE);
        JLabel lema = new JLabel("<html>Registro de estudiantes, asignación de tutores, sesiones, "
                + "seguimiento e informes en un solo lugar.</html>");
        lema.setForeground(new Color(0xD6E2F3));
        for (JLabel l : new JLabel[] {logo, escuela, sistema, lema}) {
            l.setAlignmentX(LEFT_ALIGNMENT);
        }
        p.add(logo);
        p.add(Box.createVerticalStrut(26));
        p.add(escuela);
        p.add(Box.createVerticalStrut(10));
        p.add(sistema);
        p.add(Box.createVerticalStrut(16));
        p.add(lema);
        p.add(Box.createVerticalGlue());
        JLabel version = new JLabel("Versión 1.0");
        version.setForeground(new Color(0x9DB4D6));
        version.setAlignmentX(LEFT_ALIGNMENT);
        p.add(version);
        return p;
    }

    private JPanel panelFormulario() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(Tema.SUPERFICIE);

        JPanel f = new JPanel();
        f.setOpaque(false);
        f.setLayout(new BoxLayout(f, BoxLayout.Y_AXIS));

        JLabel titulo = new JLabel("Iniciar sesión");
        titulo.setFont(Tema.fuente(Font.BOLD, 24f));
        titulo.setForeground(Tema.TEXTO);
        JLabel sub = new JLabel("Ingrese sus credenciales para continuar.");
        sub.setForeground(Tema.TEXTO_SECUNDARIO);

        txtUsuario.putClientProperty("JTextField.placeholderText", "Nombre de usuario");
        txtUsuario.putClientProperty("JTextField.leadingIcon", Iconos.get("usuario", 16));
        txtContrasena.putClientProperty("JTextField.placeholderText", "Contraseña");
        txtContrasena.putClientProperty("JTextField.leadingIcon", Iconos.get("candado", 16));
        txtContrasena.putClientProperty("JTextField.showRevealButton", true);
        for (JTextField t : new JTextField[] {txtUsuario, txtContrasena}) {
            t.putClientProperty("FlatLaf.style", "margin: 6,8,6,8");
            t.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        }
        txtUsuario.addActionListener(e -> txtContrasena.requestFocusInWindow());
        txtContrasena.addActionListener(e -> ingresar());

        lblError.setForeground(Tema.PELIGRO);

        JButton btnEntrar = Botones.primario("Iniciar sesión", null, e -> ingresar());
        btnEntrar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btnEntrar.setHorizontalAlignment(SwingConstants.CENTER);

        JButton btnConfig = new JButton("Configurar conexión a la base de datos", Iconos.get("basedatos", 14));
        btnConfig.putClientProperty("JButton.buttonType", "borderless");
        btnConfig.setForeground(Tema.TEXTO_SECUNDARIO);
        btnConfig.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnConfig.addActionListener(e -> Acciones.intentar(this, () -> {
            if (new ConfigConexionDialog(this).mostrar()) {
                lblError.setText(" ");
            }
        }));

        for (java.awt.Component c : new java.awt.Component[] {titulo, sub, txtUsuario, txtContrasena, lblError, btnEntrar, btnConfig}) {
            ((javax.swing.JComponent) c).setAlignmentX(LEFT_ALIGNMENT);
        }
        f.add(titulo);
        f.add(Box.createVerticalStrut(4));
        f.add(sub);
        f.add(Box.createVerticalStrut(28));
        f.add(etiqueta("Usuario"));
        f.add(Box.createVerticalStrut(6));
        f.add(txtUsuario);
        f.add(Box.createVerticalStrut(16));
        f.add(etiqueta("Contraseña"));
        f.add(Box.createVerticalStrut(6));
        f.add(txtContrasena);
        f.add(Box.createVerticalStrut(10));
        f.add(lblError);
        f.add(Box.createVerticalStrut(12));
        f.add(btnEntrar);
        f.add(Box.createVerticalStrut(18));
        f.add(btnConfig);
        f.setPreferredSize(new Dimension(330, f.getPreferredSize().height));

        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(0, 40, 0, 40);
        p.add(f, c);
        return p;
    }

    private JLabel etiqueta(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(Tema.fuente(Font.BOLD, 12.5f));
        l.setForeground(Tema.TEXTO);
        l.setAlignmentX(LEFT_ALIGNMENT);
        return l;
    }

    private void ingresar() {
        lblError.setText(" ");
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        try {
            servicio.iniciarSesion(txtUsuario.getText(), new String(txtContrasena.getPassword()));
            dispose();
            new VentanaPrincipal().setVisible(true);
        } catch (ValidacionException e) {
            mostrarError(e.getMessage());
            txtContrasena.setText("");
            txtContrasena.requestFocusInWindow();
        } catch (DatosException e) {
            mostrarError(e.getMessage() + " Use \"Configurar conexión\".");
        } catch (RuntimeException e) {
            mostrarError(Acciones.mensajeDe(e));
        } finally {
            setCursor(Cursor.getDefaultCursor());
        }
    }

    private void mostrarError(String mensaje) {
        lblError.setText("<html><body style='width: 300px'>" + mensaje + "</body></html>");
    }
}
