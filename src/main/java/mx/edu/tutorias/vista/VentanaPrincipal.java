package mx.edu.tutorias.vista;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JToggleButton;
import javax.swing.SwingConstants;
import mx.edu.tutorias.modelo.Usuario;
import mx.edu.tutorias.seguridad.SesionActiva;
import mx.edu.tutorias.servicio.Permiso;
import mx.edu.tutorias.servicio.Permisos;
import mx.edu.tutorias.servicio.UsuarioServicio;
import mx.edu.tutorias.vista.componentes.Acciones;
import mx.edu.tutorias.vista.componentes.Iconos;
import mx.edu.tutorias.vista.componentes.Mensajes;
import mx.edu.tutorias.vista.componentes.PanelModulo;
import mx.edu.tutorias.vista.componentes.Tema;
import mx.edu.tutorias.vista.dialogos.CambiarContrasenaDialog;
import mx.edu.tutorias.vista.paneles.GestionAsignacionesPanel;
import mx.edu.tutorias.vista.paneles.GestionEstudiantesPanel;
import mx.edu.tutorias.vista.paneles.GestionSeguimientoPanel;
import mx.edu.tutorias.vista.paneles.GestionSesionesPanel;
import mx.edu.tutorias.vista.paneles.GestionTutoresPanel;
import mx.edu.tutorias.vista.paneles.GestionUsuariosPanel;
import mx.edu.tutorias.vista.paneles.HistorialTutoriasPanel;
import mx.edu.tutorias.vista.paneles.InicioPanel;
import mx.edu.tutorias.vista.paneles.ReportesPanel;

/**
 * Menú principal: barra lateral con los módulos permitidos para el rol del
 * usuario y área central donde se muestra el módulo elegido.
 */
public class VentanaPrincipal extends JFrame implements Navegador {

    private final CardLayout tarjetas = new CardLayout();
    private final JPanel contenido = new JPanel(tarjetas);
    private final Map<String, PanelModulo> modulos = new LinkedHashMap<>();
    private final Map<String, JToggleButton> botones = new LinkedHashMap<>();
    private final ButtonGroup grupo = new ButtonGroup();
    private final JPanel menu = new JPanel();
    private HistorialTutoriasPanel historial;

    public VentanaPrincipal() {
        super("Sistema de Gestión y Control de Tutorías — Esc. Sec. Gral. Salina Cruz No. 3");
        setIconImages(Iconos.iconosVentana());
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                salir();
            }
        });

        construirMenu();
        contenido.setBackground(Tema.FONDO);

        JPanel raiz = new JPanel(new BorderLayout());
        raiz.add(menu, BorderLayout.WEST);
        raiz.add(contenido, BorderLayout.CENTER);
        setContentPane(raiz);

        setMinimumSize(new Dimension(1180, 700));
        setSize(1360, 800);
        setLocationRelativeTo(null);
        setExtendedState(MAXIMIZED_BOTH);
        mostrar("inicio");
    }

    // ------------------------------------------------------------------ menú

    private void construirMenu() {
        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
        menu.setBackground(Tema.MENU_FONDO);
        menu.setPreferredSize(new Dimension(236, 0));
        menu.setBorder(BorderFactory.createEmptyBorder(18, 12, 14, 12));

        JLabel logo = new JLabel("<html><b style='font-size:13px'>Tutorías</b><br>"
                + "<span style='font-size:9px'>ESG Salina Cruz No. 3</span></html>",
                Iconos.logoIcono(38), SwingConstants.LEFT);
        logo.setForeground(Color.WHITE);
        logo.setIconTextGap(10);
        logo.setAlignmentX(LEFT_ALIGNMENT);
        logo.setBorder(BorderFactory.createEmptyBorder(0, 6, 18, 0));
        menu.add(logo);

        seccion("PRINCIPAL");
        agregar("inicio", "Inicio", "inicio", new InicioPanel());
        boolean tutor = SesionActiva.esTutor();
        if (Permisos.puede(Permiso.VER_ESTUDIANTES)) {
            agregar("estudiantes", tutor ? "Mis estudiantes" : "Estudiantes", "estudiantes", new GestionEstudiantesPanel(this));
        }
        if (Permisos.puede(Permiso.VER_TUTORES)) {
            agregar("tutores", "Tutores", "tutores", new GestionTutoresPanel());
        }
        if (Permisos.puede(Permiso.VER_ASIGNACIONES)) {
            agregar("asignaciones", tutor ? "Mis asignaciones" : "Asignaciones", "asignaciones", new GestionAsignacionesPanel(this));
        }

        if (Permisos.puede(Permiso.VER_SESIONES) || Permisos.puede(Permiso.VER_HISTORIAL)) {
            seccion("TUTORÍAS");
        }
        if (Permisos.puede(Permiso.VER_SESIONES)) {
            agregar("sesiones", tutor ? "Mis sesiones" : "Sesiones", "sesiones", new GestionSesionesPanel());
        }
        if (Permisos.puede(Permiso.VER_SEGUIMIENTOS)) {
            agregar("seguimiento", "Seguimiento", "seguimiento", new GestionSeguimientoPanel());
        }
        if (Permisos.puede(Permiso.VER_HISTORIAL)) {
            historial = new HistorialTutoriasPanel();
            agregar("historial", "Historial", "historial", historial);
        }

        if (Permisos.puede(Permiso.VER_REPORTES) || Permisos.puede(Permiso.ADMINISTRAR_USUARIOS)) {
            seccion("ADMINISTRACIÓN");
        }
        if (Permisos.puede(Permiso.VER_REPORTES)) {
            agregar("reportes", "Informes", "reportes", new ReportesPanel());
        }
        if (Permisos.puede(Permiso.ADMINISTRAR_USUARIOS)) {
            agregar("usuarios", "Usuarios", "usuarios", new GestionUsuariosPanel());
        }

        menu.add(Box.createVerticalGlue());
        menu.add(tarjetaUsuario());
    }

    private void seccion(String titulo) {
        JLabel l = new JLabel(titulo);
        l.setFont(Tema.fuente(Font.BOLD, 10.5f));
        l.setForeground(new Color(0x7F95B5));
        l.setBorder(BorderFactory.createEmptyBorder(14, 10, 6, 0));
        l.setAlignmentX(LEFT_ALIGNMENT);
        menu.add(l);
    }

    private void agregar(String clave, String texto, String icono, PanelModulo panel) {
        modulos.put(clave, panel);
        contenido.add(panel, clave);
        JToggleButton b = new BotonMenu(texto, icono);
        b.addActionListener(e -> mostrar(clave));
        grupo.add(b);
        botones.put(clave, b);
        menu.add(b);
        menu.add(Box.createVerticalStrut(2));
    }

    private JPanel tarjetaUsuario() {
        Usuario u = SesionActiva.getUsuario();
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setOpaque(false);
        p.setAlignmentX(LEFT_ALIGNMENT);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(0x2A4A75)),
                BorderFactory.createEmptyBorder(12, 6, 0, 0)));

        String nombre = u.getNombreTutor() != null ? u.getNombreTutor() : u.getNombreUsuario();
        JLabel l = new JLabel("<html><b>" + nombre + "</b><br><span style='font-size:9px'>"
                + u.getRol().getEtiqueta() + "</span></html>",
                Iconos.get("usuario", 20, Tema.MENU_TEXTO), SwingConstants.LEFT);
        l.setForeground(Color.WHITE);
        l.setIconTextGap(8);
        l.setAlignmentX(LEFT_ALIGNMENT);
        p.add(l);
        p.add(Box.createVerticalStrut(10));
        p.add(enlace("Cambiar contraseña", "candado", () -> Acciones.intentar(this,
                () -> {
                    if (new CambiarContrasenaDialog(this).mostrar()) {
                        Mensajes.exito(this, "Su contraseña se cambió correctamente.");
                    }
                })));
        p.add(enlace("Cerrar sesión", "salir", this::cerrarSesion));
        return p;
    }

    private JButton enlace(String texto, String icono, Runnable accion) {
        JButton b = new JButton(texto, Iconos.get(icono, 16, Tema.MENU_TEXTO));
        b.setForeground(Tema.MENU_TEXTO);
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setAlignmentX(LEFT_ALIGNMENT);
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.putClientProperty("JButton.buttonType", "borderless");
        b.putClientProperty("FlatLaf.style", "hoverBackground: #1C4272; pressedBackground: #22508A; margin: 4,4,4,4");
        b.addActionListener(e -> accion.run());
        return b;
    }

    // ---------------------------------------------------------- navegación

    private void mostrar(String clave) {
        PanelModulo panel = modulos.get(clave);
        if (panel == null) {
            return;
        }
        botones.get(clave).setSelected(true);
        tarjetas.show(contenido, clave);
        panel.refrescar();
    }

    @Override
    public void abrirHistorial(String numControl) {
        if (historial == null) {
            return;
        }
        botones.get("historial").setSelected(true);
        tarjetas.show(contenido, "historial");
        historial.consultar(numControl);
    }

    private void cerrarSesion() {
        if (Mensajes.confirmar(this, "¿Desea cerrar la sesión?")) {
            new UsuarioServicio().cerrarSesion();
            dispose();
            new LoginFrame().setVisible(true);
        }
    }

    private void salir() {
        if (Mensajes.confirmar(this, "¿Desea salir del sistema?")) {
            new UsuarioServicio().cerrarSesion();
            dispose();
            System.exit(0);
        }
    }

    /** Botón del menú lateral con resaltado del módulo activo. */
    private static class BotonMenu extends JToggleButton {

        BotonMenu(String texto, String icono) {
            super(texto);
            setIcon(Iconos.get(icono, 18, Tema.MENU_TEXTO));
            setSelectedIcon(Iconos.get(icono, 18, Color.WHITE));
            setIconTextGap(12);
            setHorizontalAlignment(SwingConstants.LEFT);
            setForeground(Tema.MENU_TEXTO);
            setFont(Tema.fuente(Font.PLAIN, 13.5f));
            setFocusPainted(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(9, 12, 9, 12));
            setAlignmentX(LEFT_ALIGNMENT);
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addChangeListener(e -> {
                setForeground(isSelected() ? Color.WHITE : Tema.MENU_TEXTO);
                setFont(Tema.fuente(isSelected() ? Font.BOLD : Font.PLAIN, 13.5f));
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (isSelected()) {
                g2.setColor(new Color(0x24548F));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.setColor(new Color(0x7FB2F0));
                g2.fillRoundRect(0, 8, 3, getHeight() - 16, 3, 3);
            } else if (getModel().isRollover()) {
                g2.setColor(new Color(0x1A3F6B));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
