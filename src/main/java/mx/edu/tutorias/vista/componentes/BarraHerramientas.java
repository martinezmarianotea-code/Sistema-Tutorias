package mx.edu.tutorias.vista.componentes;

import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.LayoutManager;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

/**
 * Barra con filtros a la izquierda y acciones a la derecha.
 * Si ambos grupos no caben en una fila (pantallas angostas), las acciones
 * pasan a una segunda fila en lugar de encimarse.
 */
public class BarraHerramientas extends JPanel {

    public static final int ALTO = 32;
    private static final int SEPARACION = 8;

    private final JPanel izquierda = new JPanel(new FlowLayout(FlowLayout.LEFT, SEPARACION, 0));
    private final JPanel derecha = new JPanel(new FlowLayout(FlowLayout.RIGHT, SEPARACION, 0));
    private boolean dosFilas = false;

    public BarraHerramientas() {
        setOpaque(false);
        izquierda.setOpaque(false);
        derecha.setOpaque(false);
        setLayout(new Distribucion());
        add(izquierda);
        add(derecha);
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                boolean necesita = !cabeEnUnaFila(getWidth());
                if (necesita != dosFilas) {
                    dosFilas = necesita;
                    SwingUtilities.invokeLater(() -> {
                        revalidate();
                        repaint();
                    });
                }
            }
        });
    }

    public void agregarIzquierda(JComponent c) {
        igualarAltura(c);
        izquierda.add(c);
    }

    public void agregarDerecha(JComponent c) {
        igualarAltura(c);
        derecha.add(c);
    }

    /** Campos, combos y botones con la misma altura para que la barra se vea alineada. */
    private static void igualarAltura(JComponent c) {
        if (c instanceof JTextField || c instanceof JComboBox || c instanceof JSpinner
                || c instanceof javax.swing.AbstractButton) {
            Dimension d = c.getPreferredSize();
            c.setPreferredSize(new Dimension(d.width, ALTO));
        }
    }

    private boolean cabeEnUnaFila(int ancho) {
        return ancho <= 0
                || izquierda.getPreferredSize().width + derecha.getPreferredSize().width <= ancho;
    }

    /** Coloca los dos grupos en una o dos filas según el ancho disponible. */
    private class Distribucion implements LayoutManager {

        @Override
        public void addLayoutComponent(String name, Component comp) {
        }

        @Override
        public void removeLayoutComponent(Component comp) {
        }

        @Override
        public Dimension preferredLayoutSize(Container parent) {
            Dimension i = izquierda.getPreferredSize();
            Dimension d = derecha.getPreferredSize();
            if (dosFilas) {
                return new Dimension(Math.max(i.width, d.width), i.height + d.height + SEPARACION);
            }
            return new Dimension(i.width + d.width, Math.max(i.height, d.height));
        }

        @Override
        public Dimension minimumLayoutSize(Container parent) {
            return preferredLayoutSize(parent);
        }

        @Override
        public void layoutContainer(Container parent) {
            int ancho = parent.getWidth();
            Dimension i = izquierda.getPreferredSize();
            Dimension d = derecha.getPreferredSize();
            if (dosFilas) {
                izquierda.setBounds(0, 0, ancho, i.height);
                derecha.setBounds(0, i.height + SEPARACION, ancho, d.height);
            } else {
                int alto = Math.max(i.height, d.height);
                int anchoDerecha = Math.min(d.width, ancho);
                izquierda.setBounds(0, 0, Math.max(0, ancho - anchoDerecha), alto);
                derecha.setBounds(ancho - anchoDerecha, 0, anchoDerecha, alto);
            }
        }
    }
}
