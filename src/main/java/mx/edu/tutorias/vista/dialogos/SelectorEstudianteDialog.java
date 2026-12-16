package mx.edu.tutorias.vista.dialogos;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.KeyEvent;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import mx.edu.tutorias.modelo.Estudiante;
import mx.edu.tutorias.vista.componentes.Acciones;
import mx.edu.tutorias.vista.componentes.Botones;
import mx.edu.tutorias.vista.componentes.CampoBusqueda;
import mx.edu.tutorias.vista.componentes.ModeloTabla;
import mx.edu.tutorias.vista.componentes.Tablas;
import mx.edu.tutorias.vista.componentes.Tema;

/** Ventana para buscar y elegir un estudiante de una lista. */
public class SelectorEstudianteDialog extends JDialog {

    private final Function<String, List<Estudiante>> proveedor;
    private final ModeloTabla<Estudiante> modelo = new ModeloTabla<Estudiante>()
            .columna("No. control", 90, Estudiante::getNumControl)
            .columna("Nombre", 260, Estudiante::getNombreCompleto)
            .columna("Semestre", Integer.class, 70, Estudiante::getSemestre)
            .columna("Grupo", 60, Estudiante::getGrupo);
    private final JTable tabla = Tablas.crear(modelo);
    private final CampoBusqueda txtBuscar;
    private Estudiante elegido;

    /**
     * @param proveedor función que recibe el texto de búsqueda y regresa los estudiantes a mostrar
     */
    public SelectorEstudianteDialog(Component padre, String titulo, Function<String, List<Estudiante>> proveedor) {
        super(SwingUtilities.getWindowAncestor(padre), titulo, ModalityType.APPLICATION_MODAL);
        this.proveedor = proveedor;
        txtBuscar = new CampoBusqueda("Número de control o nombre…", this::cargar);

        JPanel raiz = new JPanel(new BorderLayout(0, 10));
        raiz.setBackground(Tema.SUPERFICIE);
        raiz.setBorder(BorderFactory.createEmptyBorder(16, 18, 14, 18));
        JLabel lTitulo = new JLabel(titulo);
        lTitulo.setFont(Tema.fuente(Font.BOLD, 16f));
        JPanel norte = new JPanel(new BorderLayout(0, 8));
        norte.setOpaque(false);
        norte.add(lTitulo, BorderLayout.NORTH);
        norte.add(txtBuscar, BorderLayout.CENTER);
        raiz.add(norte, BorderLayout.NORTH);
        raiz.add(Tablas.scroll(tabla), BorderLayout.CENTER);

        JButton btnElegir = Botones.primario("Seleccionar", "realizada", e -> elegir());
        JPanel sur = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        sur.setOpaque(false);
        sur.add(Botones.secundario("Cancelar", null, e -> dispose()));
        sur.add(btnElegir);
        raiz.add(sur, BorderLayout.SOUTH);

        Tablas.alDobleClic(tabla, modelo, est -> elegir());
        setContentPane(raiz);
        getRootPane().setDefaultButton(btnElegir);
        getRootPane().registerKeyboardAction(e -> dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        setSize(new Dimension(560, 460));
        setLocationRelativeTo(getOwner());
        cargar();
    }

    private void cargar() {
        Acciones.intentar(this, () -> {
            modelo.setDatos(proveedor.apply(txtBuscar.getTexto()));
            if (modelo.getRowCount() > 0) {
                tabla.setRowSelectionInterval(0, 0);
            }
        });
    }

    private void elegir() {
        Tablas.seleccionado(tabla, modelo).ifPresent(e -> {
            elegido = e;
            dispose();
        });
    }

    /** Muestra la ventana y regresa el estudiante elegido, si hubo. */
    public Optional<Estudiante> elegir(boolean mostrar) {
        setVisible(mostrar);
        return Optional.ofNullable(elegido);
    }
}
