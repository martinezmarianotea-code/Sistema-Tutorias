package mx.edu.tutorias.vista.componentes;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Window;
import java.awt.event.KeyEvent;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;

/**
 * Ventana modal estándar para capturar o editar un registro.
 * Las subclases construyen el formulario y escriben {@link #guardar()};
 * si guardar lanza una excepción, el mensaje se muestra dentro del diálogo
 * sin cerrarlo, para que el usuario corrija el dato.
 */
public abstract class DialogoFormulario extends JDialog {

    private final JLabel lblError = new JLabel(" ");
    private final JButton btnGuardar;
    private final JButton btnCancelar;
    private boolean guardado = false;

    protected DialogoFormulario(Component padre, String titulo, String textoGuardar) {
        super(padre == null ? null : SwingUtilities.getWindowAncestor(padre), titulo, ModalityType.APPLICATION_MODAL);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel raiz = new JPanel(new BorderLayout(0, 10));
        raiz.setBorder(BorderFactory.createEmptyBorder(18, 22, 14, 22));
        raiz.setBackground(Tema.SUPERFICIE);

        JLabel lTitulo = new JLabel(titulo);
        lTitulo.setFont(Tema.fuente(Font.BOLD, 17f));
        lTitulo.setForeground(Tema.TEXTO);
        raiz.add(lTitulo, BorderLayout.NORTH);

        lblError.setForeground(Tema.PELIGRO);
        lblError.setIcon(null);

        btnGuardar = Botones.primario(textoGuardar, "realizada", e -> intentarGuardar());
        btnCancelar = Botones.secundario("Cancelar", null, e -> dispose());
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        botones.setOpaque(false);
        botones.add(btnCancelar);
        botones.add(btnGuardar);

        JPanel pie = new JPanel(new BorderLayout(0, 8));
        pie.setOpaque(false);
        pie.add(lblError, BorderLayout.NORTH);
        pie.add(botones, BorderLayout.SOUTH);
        raiz.add(pie, BorderLayout.SOUTH);

        setContentPane(raiz);
        getRootPane().setDefaultButton(btnGuardar);
        getRootPane().registerKeyboardAction(e -> dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
    }

    /** Coloca el formulario en el centro del diálogo, ajusta el tamaño y lo centra. */
    protected void setFormulario(JComponent formulario) {
        getContentPane().add(formulario, BorderLayout.CENTER);
        pack();
        setMinimumSize(getSize());
        Window w = getOwner();
        setLocationRelativeTo(w);
    }

    /** Valida y guarda; lanza excepción con mensaje para el usuario si algo falla. */
    protected abstract void guardar() throws Exception;

    private void intentarGuardar() {
        try {
            guardar();
            guardado = true;
            dispose();
        } catch (Exception e) {
            lblError.setText("<html><body style='width: 340px'><b>No se pudo guardar:</b> " + escapar(Acciones.mensajeDe(e)) + "</html>");
            lblError.setIcon(Iconos.get("alerta", 16, Tema.PELIGRO));
            pack();
        }
    }

    /** Muestra el diálogo (bloquea) y regresa true si se guardó. */
    public boolean mostrar() {
        setVisible(true);
        return guardado;
    }

    /** Cierra el diálogo indicando que la operación se completó (fuera del botón Guardar). */
    protected void cerrarComoGuardado() {
        guardado = true;
        dispose();
    }

    /** Convierte el diálogo en solo lectura: oculta "Guardar" y el botón de cancelar dice "Cerrar". */
    protected void modoConsulta() {
        btnGuardar.setVisible(false);
        btnCancelar.setText("Cerrar");
        getRootPane().setDefaultButton(btnCancelar);
    }

    private static String escapar(String s) {
        return s == null ? "" : s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    /** Color de fondo para campos de solo lectura. */
    protected static final Color FONDO_LECTURA = new Color(0xF3F4F6);
}
