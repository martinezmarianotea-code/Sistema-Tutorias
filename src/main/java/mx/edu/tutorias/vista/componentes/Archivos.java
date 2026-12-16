package mx.edu.tutorias.vista.componentes;

import java.awt.Component;
import java.awt.Desktop;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import javax.swing.JFileChooser;
import javax.swing.filechooser.FileNameExtensionFilter;

/** Diálogos para guardar archivos y abrirlos con el programa predeterminado. */
public final class Archivos {

    private Archivos() {
    }

    /** Pide al usuario dónde guardar un PDF. Agrega la extensión y confirma si ya existe. */
    public static Optional<Path> elegirDestinoPDF(Component padre, String nombreSugerido) {
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Guardar PDF");
        fc.setFileFilter(new FileNameExtensionFilter("Documento PDF (*.pdf)", "pdf"));
        fc.setSelectedFile(new File(fc.getCurrentDirectory(), nombreSugerido));
        if (fc.showSaveDialog(padre) != JFileChooser.APPROVE_OPTION) {
            return Optional.empty();
        }
        File f = fc.getSelectedFile();
        if (!f.getName().toLowerCase().endsWith(".pdf")) {
            f = new File(f.getParentFile(), f.getName() + ".pdf");
        }
        if (f.exists() && !Mensajes.confirmar(padre, "El archivo " + f.getName() + " ya existe. ¿Desea reemplazarlo?")) {
            return Optional.empty();
        }
        return Optional.of(f.toPath());
    }

    /** Ofrece abrir el archivo recién generado. */
    public static void ofrecerAbrir(Component padre, Path archivo) {
        if (!Files.exists(archivo)) {
            return;
        }
        boolean puedeAbrir = Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.OPEN);
        if (puedeAbrir && Mensajes.confirmar(padre, "PDF generado:\n" + archivo + "\n\n¿Desea abrirlo ahora?")) {
            Acciones.intentar(padre, () -> Desktop.getDesktop().open(archivo.toFile()));
        } else if (!puedeAbrir) {
            Mensajes.exito(padre, "PDF generado:\n" + archivo);
        }
    }
}
