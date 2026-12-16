package mx.edu.tutorias.vista.componentes;

import com.formdev.flatlaf.extras.FlatSVGIcon;
import java.awt.Color;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import javax.swing.Icon;
import javax.swing.ImageIcon;

/** Carga los íconos SVG de /img/iconos y los colorea al tamaño indicado. */
public final class Iconos {

    private Iconos() {
    }

    public static Icon get(String nombre, int tamano, Color color) {
        FlatSVGIcon icono = new FlatSVGIcon("img/iconos/" + nombre + ".svg", tamano, tamano);
        icono.setColorFilter(new FlatSVGIcon.ColorFilter(c -> color));
        return icono;
    }

    public static Icon get(String nombre, int tamano) {
        return get(nombre, tamano, Tema.TEXTO_SECUNDARIO);
    }

    /** Íconos de la ventana (barra de tareas) en varios tamaños. */
    public static List<Image> iconosVentana() {
        List<Image> lista = new ArrayList<>();
        for (int t : new int[] {16, 24, 32, 48, 64, 128}) {
            lista.add(logo(t));
        }
        return lista;
    }

    /** Logotipo de la aplicación: libro blanco sobre fondo azul redondeado. */
    public static Image logo(int tamano) {
        BufferedImage img = new BufferedImage(tamano, tamano, BufferedImage.TYPE_INT_ARGB);
        java.awt.Graphics2D g = img.createGraphics();
        g.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(Tema.PRIMARIO);
        int arco = Math.max(4, tamano / 4);
        g.fillRoundRect(0, 0, tamano, tamano, arco, arco);
        int margen = Math.max(2, tamano / 6);
        Icon libro = get("escuela", tamano - margen * 2, Color.WHITE);
        libro.paintIcon(null, g, margen, margen);
        g.dispose();
        return img;
    }

    public static ImageIcon logoIcono(int tamano) {
        return new ImageIcon(logo(tamano));
    }
}
