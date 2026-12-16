package mx.edu.tutorias.vista.componentes;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;

/** Tarjeta con un número grande y su descripción (indicador). */
public class TarjetaIndicador extends JPanel {

    private final Color acento;

    public TarjetaIndicador(String titulo, int valor, String detalle, Color acento) {
        super(new BorderLayout());
        this.acento = acento;
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));
        setPreferredSize(new Dimension(190, 104));

        JPanel textos = new JPanel();
        textos.setOpaque(false);
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));

        JLabel lTitulo = new JLabel(titulo.toUpperCase());
        lTitulo.setFont(Tema.fuente(Font.BOLD, 11f));
        lTitulo.setForeground(Tema.TEXTO_SECUNDARIO);

        JLabel lValor = new JLabel(String.valueOf(valor));
        lValor.setFont(Tema.fuente(Font.BOLD, 30f));
        lValor.setForeground(acento);

        JLabel lDetalle = new JLabel(detalle);
        lDetalle.setFont(Tema.fuente(Font.PLAIN, 12f));
        lDetalle.setForeground(Tema.TEXTO_SECUNDARIO);

        textos.add(lTitulo);
        textos.add(lValor);
        textos.add(lDetalle);
        add(textos, BorderLayout.CENTER);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(Tema.SUPERFICIE);
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
        g2.setColor(Tema.BORDE);
        g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
        g2.setColor(acento);
        g2.fillRoundRect(0, 12, 4, getHeight() - 24, 4, 4);
        g2.dispose();
        super.paintComponent(g);
    }
}
