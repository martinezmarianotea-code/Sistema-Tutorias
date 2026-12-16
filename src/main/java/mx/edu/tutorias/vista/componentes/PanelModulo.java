package mx.edu.tutorias.vista.componentes;

import java.awt.BorderLayout;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * Base de todos los módulos de la ventana principal: encabezado con título y
 * descripción, barra de herramientas y contenido. Cada módulo implementa
 * {@link #refrescar()} para recargar sus datos al mostrarse.
 */
public abstract class PanelModulo extends JPanel {

    private final BarraHerramientas barra = new BarraHerramientas();
    private final JLabel lblConteo = new JLabel();

    protected PanelModulo(String titulo, String descripcion) {
        super(new BorderLayout(0, 14));
        setBackground(Tema.FONDO);
        setBorder(BorderFactory.createEmptyBorder(22, 26, 22, 26));

        JPanel encabezado = new JPanel();
        encabezado.setOpaque(false);
        encabezado.setLayout(new BoxLayout(encabezado, BoxLayout.Y_AXIS));
        JLabel lTitulo = new JLabel(titulo);
        lTitulo.setFont(Tema.fuente(Font.BOLD, 22f));
        lTitulo.setForeground(Tema.TEXTO);
        JLabel lDesc = new JLabel(descripcion);
        lDesc.setForeground(Tema.TEXTO_SECUNDARIO);
        encabezado.add(lTitulo);
        encabezado.add(Box.createVerticalStrut(2));
        encabezado.add(lDesc);
        encabezado.add(Box.createVerticalStrut(14));

        lblConteo.setForeground(Tema.TEXTO_SECUNDARIO);
        barra.setAlignmentX(LEFT_ALIGNMENT);
        lTitulo.setAlignmentX(LEFT_ALIGNMENT);
        lDesc.setAlignmentX(LEFT_ALIGNMENT);
        encabezado.add(barra);

        add(encabezado, BorderLayout.NORTH);
    }

    /** Agrega componentes a la izquierda de la barra (búsqueda, filtros). */
    protected void herramientaIzquierda(JComponent... componentes) {
        for (JComponent c : componentes) {
            barra.agregarIzquierda(c);
        }
    }

    /** Agrega componentes a la derecha de la barra (botones de acción). */
    protected void herramientaDerecha(JComponent... componentes) {
        for (JComponent c : componentes) {
            barra.agregarDerecha(c);
        }
    }

    /** Coloca el contenido principal del módulo, con un pie que muestra el conteo de registros. */
    protected void contenido(JComponent componente) {
        JPanel centro = new JPanel(new BorderLayout(0, 6));
        centro.setOpaque(false);
        centro.add(componente, BorderLayout.CENTER);
        centro.add(lblConteo, BorderLayout.SOUTH);
        add(centro, BorderLayout.CENTER);
    }

    protected void setConteo(int n, String singular, String plural) {
        lblConteo.setText(n + " " + (n == 1 ? singular : plural));
    }

    /** Etiqueta para un filtro en la barra de herramientas. */
    protected static JLabel etiqueta(String texto) {
        JLabel l = new JLabel(texto);
        l.setForeground(Tema.TEXTO_SECUNDARIO);
        return l;
    }

    /** Recarga los datos del módulo. Se llama cada vez que el módulo se muestra. */
    public abstract void refrescar();
}
