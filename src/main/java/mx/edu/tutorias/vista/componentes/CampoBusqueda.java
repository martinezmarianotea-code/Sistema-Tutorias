package mx.edu.tutorias.vista.componentes;

import javax.swing.JTextField;
import javax.swing.Timer;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/**
 * Campo de búsqueda con ícono y texto de ayuda. Ejecuta la búsqueda
 * automáticamente 300 ms después de que el usuario deja de escribir.
 */
public class CampoBusqueda extends JTextField {

    public CampoBusqueda(String ayuda, Runnable alBuscar) {
        super(22);
        putClientProperty("JTextField.placeholderText", ayuda);
        putClientProperty("JTextField.leadingIcon", Iconos.get("buscar", 15));
        putClientProperty("JTextField.showClearButton", true);
        Timer espera = new Timer(300, e -> alBuscar.run());
        espera.setRepeats(false);
        getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                espera.restart();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                espera.restart();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                espera.restart();
            }
        });
        addActionListener(e -> {
            espera.stop();
            alBuscar.run();
        });
    }

    public String getTexto() {
        return getText().trim();
    }
}
