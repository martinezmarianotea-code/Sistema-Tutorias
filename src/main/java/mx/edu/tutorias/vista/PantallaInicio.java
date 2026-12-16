package mx.edu.tutorias.vista;

import java.awt.BorderLayout;
import java.awt.Font;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JWindow;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;
import mx.edu.tutorias.config.ConexionBD;
import mx.edu.tutorias.config.ConfigBD;
import mx.edu.tutorias.config.ServidorIntegrado;
import mx.edu.tutorias.vista.componentes.Iconos;
import mx.edu.tutorias.vista.componentes.Mensajes;
import mx.edu.tutorias.vista.componentes.Tema;

/**
 * Pantalla que se muestra mientras se enciende el MySQL incluido con el programa.
 * Al terminar abre la ventana de inicio de sesión.
 */
public class PantallaInicio extends JWindow {

    private final JLabel lblEstado = new JLabel("Iniciando…", SwingConstants.CENTER);

    public PantallaInicio() {
        setIconImages(Iconos.iconosVentana());
        JPanel panel = new JPanel(new BorderLayout(0, 14));
        panel.setBackground(Tema.MENU_FONDO);
        panel.setBorder(BorderFactory.createEmptyBorder(28, 36, 26, 36));

        JLabel titulo = new JLabel("<html><div style='text-align:center'>Sistema de Gestión<br>y Control de Tutorías</div></html>",
                Iconos.logoIcono(56), SwingConstants.CENTER);
        titulo.setHorizontalTextPosition(SwingConstants.CENTER);
        titulo.setVerticalTextPosition(SwingConstants.BOTTOM);
        titulo.setIconTextGap(12);
        titulo.setForeground(java.awt.Color.WHITE);
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 18f));

        lblEstado.setForeground(Tema.MENU_TEXTO);
        JProgressBar barra = new JProgressBar();
        barra.setIndeterminate(true);

        JPanel abajo = new JPanel(new BorderLayout(0, 8));
        abajo.setOpaque(false);
        abajo.add(lblEstado, BorderLayout.NORTH);
        abajo.add(barra, BorderLayout.SOUTH);

        panel.add(titulo, BorderLayout.CENTER);
        panel.add(abajo, BorderLayout.SOUTH);
        setContentPane(panel);
        setSize(420, 280);
        setLocationRelativeTo(null);
    }

    /** Enciende el MySQL incluido y luego abre el inicio de sesión. */
    public void iniciar() {
        setVisible(true);
        new SwingWorker<ConfigBD, String>() {
            @Override
            protected ConfigBD doInBackground() throws Exception {
                return ServidorIntegrado.iniciar(this::publish);
            }

            @Override
            protected void process(List<String> mensajes) {
                lblEstado.setText(mensajes.get(mensajes.size() - 1));
            }

            @Override
            protected void done() {
                dispose();
                try {
                    ConexionBD.configurar(get());
                } catch (java.util.concurrent.ExecutionException e) {
                    Throwable causa = e.getCause();
                    if (causa instanceof ServidorIntegrado.YaAbiertoException) {
                        Mensajes.advertencia(null, causa.getMessage()
                                + "\nBusque su ventana en la barra de tareas.");
                        System.exit(0);
                        return;
                    }
                    java.util.logging.Logger.getLogger(PantallaInicio.class.getName())
                            .log(java.util.logging.Level.SEVERE, "No se pudo iniciar el MySQL incluido", causa);
                    Mensajes.error(null, "No se pudo iniciar la base de datos incluida.\n"
                            + causa.getMessage()
                            + "\n\nA continuación puede configurar otro servidor MySQL.");
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                new LoginFrame().setVisible(true);
            }
        }.execute();
    }
}
