package mx.edu.tutorias.vista.paneles;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.nio.file.Path;
import java.util.Optional;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JEditorPane;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import mx.edu.tutorias.modelo.Asignacion;
import mx.edu.tutorias.modelo.EstadoAsignacion;
import mx.edu.tutorias.modelo.EstadoSesion;
import mx.edu.tutorias.modelo.Estudiante;
import mx.edu.tutorias.modelo.Seguimiento;
import mx.edu.tutorias.modelo.Sesion;
import mx.edu.tutorias.reportes.GeneradorPDF;
import mx.edu.tutorias.seguridad.SesionActiva;
import mx.edu.tutorias.servicio.EstudianteServicio;
import mx.edu.tutorias.servicio.HistorialServicio;
import mx.edu.tutorias.servicio.HistorialServicio.Historial;
import mx.edu.tutorias.util.Formatos;
import mx.edu.tutorias.vista.componentes.Acciones;
import mx.edu.tutorias.vista.componentes.Archivos;
import mx.edu.tutorias.vista.componentes.Botones;
import mx.edu.tutorias.vista.componentes.Iconos;
import mx.edu.tutorias.vista.componentes.ModeloTabla;
import mx.edu.tutorias.vista.componentes.PanelModulo;
import mx.edu.tutorias.vista.componentes.Tablas;
import mx.edu.tutorias.vista.componentes.Tema;
import mx.edu.tutorias.vista.dialogos.SelectorEstudianteDialog;

/** Módulo 7: historial completo de tutorías de un estudiante, ordenado por fecha. */
public class HistorialTutoriasPanel extends PanelModulo {

    private final HistorialServicio servicio = new HistorialServicio();
    private final EstudianteServicio estudianteServicio = new EstudianteServicio();

    private final JTextField txtNumControl = new JTextField(12);
    private final JButton btnPdf;
    private final CardLayout tarjetas = new CardLayout();
    private final JPanel centro = new JPanel(tarjetas);
    private final JPanel datos = new JPanel(new GridLayout(2, 4, 18, 6));
    private Historial actual;

    private final ModeloTabla<Seguimiento> mSeguimientos = new ModeloTabla<Seguimiento>()
            .columna("Fecha sesión", 95, s -> Formatos.fecha(s.getFechaSesion()))
            .columna("Tema", 200, Seguimiento::getTemaSesion)
            .columna("Tutor", 180, Seguimiento::getNombreTutor)
            .columna("Acuerdos", 280, Seguimiento::getAcuerdos)
            .columna("Atención", Boolean.class, 80, Seguimiento::isRequiereAtencion);
    private final JTable tSeguimientos = Tablas.crear(mSeguimientos);
    private final JEditorPane detalle = new JEditorPane("text/html", "");

    private final ModeloTabla<Sesion> mSesiones = new ModeloTabla<Sesion>()
            .columna("Fecha", 90, s -> Formatos.fecha(s.getFecha()))
            .columna("Hora", 60, s -> Formatos.hora(s.getHora()))
            .columna("Tutor", 190, Sesion::getNombreTutor)
            .columna("Tema", 300, Sesion::getTema)
            .columna("Estado", EstadoSesion.class, 100, Sesion::getEstado)
            .columna("Seguimientos", Integer.class, 95, Sesion::getTotalSeguimientos);

    private final ModeloTabla<Asignacion> mAsignaciones = new ModeloTabla<Asignacion>()
            .columna("ID", Integer.class, 50, Asignacion::getIdAsignacion)
            .columna("Tutor", 260, Asignacion::getNombreTutor)
            .columna("Fecha de asignación", 140, a -> Formatos.fecha(a.getFechaAsignacion()))
            .columna("Estado", EstadoAsignacion.class, 110, Asignacion::getEstado);

    public HistorialTutoriasPanel() {
        super("Historial de tutorías", "Consulte las sesiones, observaciones, acuerdos y avances de un estudiante.");
        txtNumControl.putClientProperty("JTextField.placeholderText", "No. de control");
        txtNumControl.addActionListener(e -> consultar(txtNumControl.getText()));
        btnPdf = Botones.secundario("Exportar PDF", "pdf", e -> exportar());
        btnPdf.setEnabled(false);
        herramientaIzquierda(txtNumControl,
                Botones.primario("Consultar", "buscar", e -> consultar(txtNumControl.getText())),
                Botones.secundario("Elegir de la lista…", "estudiantes", e -> elegir()));
        herramientaDerecha(btnPdf);

        centro.setOpaque(false);
        centro.add(vacio(), "vacio");
        centro.add(resultado(), "resultado");
        contenido(centro);
    }

    private JPanel vacio() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(Tema.SUPERFICIE);
        p.setBorder(BorderFactory.createLineBorder(Tema.BORDE));
        JLabel l = new JLabel("<html><center>Escriba el número de control y presione <b>Consultar</b>,<br>"
                + "o elija un estudiante de la lista.</center></html>", Iconos.get("historial", 40), SwingConstants.CENTER);
        l.setVerticalTextPosition(SwingConstants.BOTTOM);
        l.setHorizontalTextPosition(SwingConstants.CENTER);
        l.setIconTextGap(12);
        l.setForeground(Tema.TEXTO_SECUNDARIO);
        p.add(l, BorderLayout.CENTER);
        return p;
    }

    private JPanel resultado() {
        datos.setBackground(Tema.SUPERFICIE);
        datos.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Tema.BORDE), BorderFactory.createEmptyBorder(12, 16, 12, 16)));

        detalle.setEditable(false);
        detalle.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        detalle.putClientProperty(JEditorPane.HONOR_DISPLAY_PROPERTIES, true);
        detalle.setFont(Tema.fuente(Font.PLAIN, 13));
        tSeguimientos.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                mostrarDetalle();
            }
        });
        JScrollPane spDetalle = new JScrollPane(detalle);
        spDetalle.setBorder(BorderFactory.createLineBorder(Tema.BORDE));
        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, Tablas.scroll(tSeguimientos), spDetalle);
        split.setResizeWeight(0.55);
        split.setBorder(null);
        split.setOpaque(false);

        JTabbedPane pestanas = new JTabbedPane();
        pestanas.addTab("Seguimiento", Iconos.get("seguimiento", 15), split);
        pestanas.addTab("Sesiones", Iconos.get("sesiones", 15), Tablas.scroll(Tablas.crear(mSesiones)));
        pestanas.addTab("Asignaciones", Iconos.get("asignaciones", 15), Tablas.scroll(Tablas.crear(mAsignaciones)));

        JPanel p = new JPanel(new BorderLayout(0, 12));
        p.setOpaque(false);
        p.add(datos, BorderLayout.NORTH);
        p.add(pestanas, BorderLayout.CENTER);
        return p;
    }

    /** Abre el historial de un estudiante (también lo usan otros módulos). */
    public void consultar(String numControl) {
        Acciones.intentar(this, () -> {
            actual = servicio.consultar(numControl);
            txtNumControl.setText(actual.estudiante().getNumControl());
            pintar();
        });
    }

    private void elegir() {
        Acciones.intentar(this, () -> {
            String titulo = SesionActiva.esTutor() ? "Mis estudiantes" : "Seleccionar estudiante";
            Optional<Estudiante> e = new SelectorEstudianteDialog(this, titulo, estudianteServicio::listar).elegir(true);
            e.ifPresent(est -> consultar(est.getNumControl()));
        });
    }

    private void pintar() {
        Estudiante e = actual.estudiante();
        datos.removeAll();
        dato("Estudiante", e.getNombreCompleto());
        dato("Número de control", e.getNumControl());
        dato("Semestre y grupo", e.getSemestre() + "° " + e.getGrupo());
        dato("Teléfono", e.getTelefono());
        dato("Tutor actual", actual.asignacionActual().map(Asignacion::getNombreTutor).orElse("Sin tutor asignado"));
        dato("Asignado desde", actual.asignacionActual().map(a -> Formatos.fecha(a.getFechaAsignacion())).orElse("—"));
        long realizadas = actual.sesiones().stream().filter(s -> s.getEstado() == EstadoSesion.REALIZADA).count();
        dato("Sesiones realizadas", realizadas + " de " + actual.sesiones().size());
        boolean atencion = !actual.seguimientos().isEmpty() && actual.seguimientos().get(0).isRequiereAtencion();
        dato("Requiere atención", atencion ? "Sí (según su último seguimiento)" : "No");
        datos.revalidate();
        datos.repaint();

        mSeguimientos.setDatos(actual.seguimientos());
        mSesiones.setDatos(actual.sesiones());
        mAsignaciones.setDatos(actual.asignaciones());
        if (!actual.seguimientos().isEmpty()) {
            tSeguimientos.setRowSelectionInterval(0, 0);
        }
        mostrarDetalle();
        setConteo(actual.seguimientos().size(), "seguimiento registrado", "seguimientos registrados");
        btnPdf.setEnabled(true);
        tarjetas.show(centro, "resultado");
    }

    private void dato(String etiqueta, String valor) {
        JLabel l = new JLabel("<html><span style='color:#6B7280;font-size:10px'>" + etiqueta.toUpperCase()
                + "</span><br><b>" + html(valor) + "</b></html>");
        datos.add(l);
    }

    private void mostrarDetalle() {
        Optional<Seguimiento> sel = Tablas.seleccionado(tSeguimientos, mSeguimientos);
        if (sel.isEmpty()) {
            detalle.setText("<html><body style='font-family:sans-serif;color:#6B7280'>"
                    + (mSeguimientos.getRowCount() == 0 ? "El estudiante todavía no tiene seguimientos registrados."
                    : "Seleccione un seguimiento para ver el detalle.") + "</body></html>");
            return;
        }
        Seguimiento s = sel.get();
        detalle.setText("<html><body style='font-family:sans-serif;font-size:11px'>"
                + "<b style='color:#1E4E8C'>" + Formatos.fecha(s.getFechaSesion()) + " · " + html(s.getTemaSesion())
                + "</b> &nbsp; <span style='color:#6B7280'>Tutor: " + html(s.getNombreTutor()) + "</span>"
                + (s.isRequiereAtencion() ? " &nbsp; <b style='color:#B42318'>REQUIERE ATENCIÓN</b>" : "")
                + "<p><b>Observaciones:</b> " + html(s.getObservaciones()) + "</p>"
                + "<p><b>Acuerdos:</b> " + html(s.getAcuerdos()) + "</p>"
                + "<p><b>Avances:</b> " + html(s.getAvances()) + "</p></body></html>");
        detalle.setCaretPosition(0);
    }

    private void exportar() {
        if (actual == null) {
            return;
        }
        Optional<Path> destino = Archivos.elegirDestinoPDF(this,
                "Historial_" + actual.estudiante().getNumControl() + ".pdf");
        destino.ifPresent(ruta -> {
            if (Acciones.intentar(this, () -> new GeneradorPDF(SesionActiva.getUsuario().getNombreUsuario())
                    .historial(actual, ruta))) {
                Archivos.ofrecerAbrir(this, ruta);
            }
        });
    }

    private static String html(String s) {
        return s == null ? "" : s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\n", "<br>");
    }

    @Override
    public void refrescar() {
        if (actual != null) {
            String clave = actual.estudiante().getNumControl();
            Acciones.intentar(this, () -> {
                actual = servicio.consultar(clave);
                pintar();
            });
        }
    }
}
