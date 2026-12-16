package mx.edu.tutorias.vista.componentes;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.event.ActionListener;
import javax.swing.JButton;

/** Fábrica de botones con estilo consistente. */
public final class Botones {

    private Botones() {
    }

    /** Botón principal (relleno azul). */
    public static JButton primario(String texto, String icono, ActionListener accion) {
        JButton b = base(texto, icono, Color.WHITE, accion);
        b.setBackground(Tema.PRIMARIO);
        b.setForeground(Color.WHITE);
        b.putClientProperty("FlatLaf.style", "margin: 5,14,5,14; borderWidth: 0; focusWidth: 0; font: bold;"
                + "hoverBackground: #163A69; pressedBackground: #12325A");
        return b;
    }

    /** Botón secundario (contorno). */
    public static JButton secundario(String texto, String icono, ActionListener accion) {
        return base(texto, icono, Tema.TEXTO, accion);
    }

    /** Botón para acciones destructivas o de cancelación. */
    public static JButton peligro(String texto, String icono, ActionListener accion) {
        JButton b = base(texto, icono, Tema.PELIGRO, accion);
        b.setForeground(Tema.PELIGRO);
        return b;
    }

    private static JButton base(String texto, String icono, Color colorIcono, ActionListener accion) {
        JButton b = new JButton(texto);
        if (icono != null) {
            b.setIcon(Iconos.get(icono, 16, colorIcono));
            b.setIconTextGap(6);
        }
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.putClientProperty("FlatLaf.style", "margin: 5,12,5,12");
        if (accion != null) {
            b.addActionListener(accion);
        }
        return b;
    }
}
