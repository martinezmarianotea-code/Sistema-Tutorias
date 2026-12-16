package mx.edu.tutorias.vista.componentes;

import java.awt.Component;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

/**
 * Panel de formulario en dos columnas (etiqueta | campo) construido con GridBagLayout.
 * Los campos obligatorios se marcan con un asterisco rojo.
 */
public class Formulario extends JPanel {

    private int fila = 0;

    public Formulario() {
        super(new GridBagLayout());
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));
    }

    /** Agrega una fila etiqueta + campo. */
    public Formulario campo(String etiqueta, boolean obligatorio, JComponent componente) {
        JLabel l = new JLabel(obligatorio
                ? "<html>" + etiqueta + " <font color='#B42318'>*</font></html>"
                : etiqueta);
        l.setForeground(Tema.TEXTO);
        l.setLabelFor(componente);

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = fila;
        c.anchor = componente instanceof JScrollPane ? GridBagConstraints.NORTHWEST : GridBagConstraints.WEST;
        c.insets = new Insets(componente instanceof JScrollPane ? 9 : 6, 0, 6, 14);
        add(l, c);

        c = new GridBagConstraints();
        c.gridx = 1;
        c.gridy = fila;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(6, 0, 6, 0);
        if (componente instanceof JScrollPane) {
            c.fill = GridBagConstraints.BOTH;
            c.weighty = 1;
        }
        add(componente, c);
        fila++;
        return this;
    }

    /** Agrega un componente que ocupa las dos columnas. */
    public Formulario completo(Component componente) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = fila++;
        c.gridwidth = 2;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(6, 0, 6, 0);
        add(componente, c);
        return this;
    }

    /** Área de texto multilínea con ajuste de palabra, dentro de un scroll. */
    public static JScrollPane areaTexto(JTextArea area, int filas) {
        area.setRows(filas);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setFont(Tema.fuente(java.awt.Font.PLAIN, 13));
        area.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
        JScrollPane sp = new JScrollPane(area);
        sp.setPreferredSize(new java.awt.Dimension(380, filas * 22 + 16));
        return sp;
    }

    /** Nota pequeña en gris (ayuda o aclaración). */
    public static JLabel nota(String texto) {
        // Ancho fijo para que el texto se ajuste en varias líneas en lugar de ensanchar la ventana.
        JLabel l = new JLabel("<html><body style='width: 360px'>" + texto + "</body></html>");
        l.setForeground(Tema.TEXTO_SECUNDARIO);
        l.setFont(Tema.fuente(java.awt.Font.PLAIN, 12));
        return l;
    }
}
