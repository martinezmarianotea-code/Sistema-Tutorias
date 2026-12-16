package mx.edu.tutorias.vista.componentes;

import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.FlatLightLaf;
import java.awt.Color;
import java.awt.Font;
import java.util.HashMap;
import java.util.Map;
import javax.swing.UIManager;

/**
 * Colores, tipografía y configuración visual (FlatLaf) de toda la aplicación.
 */
public final class Tema {

    public static final Color PRIMARIO = new Color(0x1E4E8C);
    public static final Color PRIMARIO_OSCURO = new Color(0x163A69);
    public static final Color PRIMARIO_CLARO = new Color(0xE8F0FB);
    public static final Color FONDO = new Color(0xF4F6FA);
    public static final Color SUPERFICIE = Color.WHITE;
    public static final Color BORDE = new Color(0xDDE2EA);
    public static final Color TEXTO = new Color(0x1F2937);
    public static final Color TEXTO_SECUNDARIO = new Color(0x6B7280);
    public static final Color EXITO = new Color(0x1E7B3A);
    public static final Color ADVERTENCIA = new Color(0xA65F00);
    public static final Color PELIGRO = new Color(0xB42318);
    public static final Color INFO = new Color(0x1D5FB4);
    public static final Color NEUTRO = new Color(0x667085);
    public static final Color MENU_FONDO = new Color(0x12325A);
    public static final Color MENU_TEXTO = new Color(0xC9D6E8);

    private Tema() {
    }

    /** Aplica el tema FlatLaf con la paleta institucional. Llamar antes de crear ventanas. */
    public static void aplicar() {
        Map<String, String> extra = new HashMap<>();
        extra.put("@accentColor", hex(PRIMARIO));
        extra.put("@background", hex(FONDO));
        FlatLaf.setGlobalExtraDefaults(extra);
        FlatLightLaf.setup();

        // Se conserva la fuente nativa del sistema (Segoe UI en Windows) y solo se ajusta el tamaño.
        Font nativa = UIManager.getFont("defaultFont");
        UIManager.put("defaultFont", nativa != null ? nativa.deriveFont(Font.PLAIN, 13f)
                : new Font(Font.SANS_SERIF, Font.PLAIN, 13));
        UIManager.put("Button.arc", 8);
        UIManager.put("Component.arc", 8);
        UIManager.put("TextComponent.arc", 8);
        UIManager.put("CheckBox.arc", 4);
        UIManager.put("Component.focusWidth", 1);
        UIManager.put("Component.innerFocusWidth", 0);
        UIManager.put("ScrollBar.thumbArc", 999);
        UIManager.put("ScrollBar.thumbInsets", new java.awt.Insets(2, 2, 2, 2));
        UIManager.put("ScrollBar.width", 10);
        UIManager.put("Table.rowHeight", 30);
        UIManager.put("Table.showHorizontalLines", true);
        UIManager.put("Table.showVerticalLines", false);
        UIManager.put("Table.intercellSpacing", new java.awt.Dimension(0, 1));
        UIManager.put("Table.gridColor", new Color(0xEEF1F5));
        UIManager.put("Table.selectionBackground", PRIMARIO_CLARO);
        UIManager.put("Table.selectionForeground", TEXTO);
        UIManager.put("Table.selectionInactiveBackground", PRIMARIO_CLARO);
        UIManager.put("Table.selectionInactiveForeground", TEXTO);
        UIManager.put("TableHeader.height", 32);
        UIManager.put("TableHeader.background", new Color(0xF8FAFC));
        UIManager.put("TableHeader.separatorColor", BORDE);
        UIManager.put("TableHeader.bottomSeparatorColor", BORDE);
        UIManager.put("TabbedPane.selectedBackground", SUPERFICIE);
        UIManager.put("TabbedPane.underlineColor", PRIMARIO);
        UIManager.put("TabbedPane.tabHeight", 34);
        UIManager.put("TitlePane.unifiedBackground", false);
    }

    public static Font fuente(int estilo, float tamano) {
        Font base = UIManager.getFont("defaultFont");
        if (base == null) {
            base = new Font(Font.SANS_SERIF, Font.PLAIN, 13);
        }
        return base.deriveFont(estilo, tamano);
    }

    private static String hex(Color c) {
        return String.format("#%06X", c.getRGB() & 0xFFFFFF);
    }
}
