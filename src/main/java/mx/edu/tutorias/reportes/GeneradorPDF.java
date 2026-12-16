package mx.edu.tutorias.reportes;

import com.lowagie.text.Chunk;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfPageEventHelper;
import com.lowagie.text.pdf.PdfWriter;
import java.awt.Color;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;

import mx.edu.tutorias.modelo.ActividadTutor;
import mx.edu.tutorias.modelo.Asignacion;
import mx.edu.tutorias.modelo.Estudiante;
import mx.edu.tutorias.modelo.ResumenGeneral;
import mx.edu.tutorias.modelo.Seguimiento;
import mx.edu.tutorias.modelo.Sesion;
import mx.edu.tutorias.servicio.HistorialServicio.Historial;
import mx.edu.tutorias.servicio.ReporteServicio.Informe;
import mx.edu.tutorias.util.Formatos;

/**
 * Genera los documentos PDF del sistema (informe de actividades e historial
 * de un estudiante) con la biblioteca OpenPDF.
 */
public class GeneradorPDF {

    public static final String ESCUELA = "Escuela Secundaria General Salina Cruz No. 3";
    public static final String SISTEMA = "Sistema de Gestión y Control de Tutorías";

    private static final Color AZUL = new Color(0x1E, 0x4E, 0x8C);
    private static final Color GRIS_FONDO = new Color(0xF1, 0xF4, 0xF8);
    private static final Color GRIS_TEXTO = new Color(0x6B, 0x72, 0x80);
    private static final Color ROJO = new Color(0xB4, 0x23, 0x18);

    private static final Font F_TITULO = new Font(Font.HELVETICA, 16, Font.BOLD, AZUL);
    private static final Font F_SUBTITULO = new Font(Font.HELVETICA, 12, Font.BOLD, AZUL);
    private static final Font F_NORMAL = new Font(Font.HELVETICA, 9, Font.NORMAL, Color.DARK_GRAY);
    private static final Font F_NEGRITA = new Font(Font.HELVETICA, 9, Font.BOLD, Color.DARK_GRAY);
    private static final Font F_PEQUENA = new Font(Font.HELVETICA, 8, Font.NORMAL, GRIS_TEXTO);
    private static final Font F_ENCABEZADO = new Font(Font.HELVETICA, 8.5f, Font.BOLD, Color.WHITE);
    private static final Font F_CIFRA = new Font(Font.HELVETICA, 18, Font.BOLD, AZUL);
    private static final Font F_ALERTA = new Font(Font.HELVETICA, 9, Font.BOLD, ROJO);

    private final String generadoPor;

    public GeneradorPDF(String generadoPor) {
        this.generadoPor = generadoPor;
    }

    // =====================================================================
    //  Informe general de actividades
    // =====================================================================

    public void informe(Informe inf, Path destino) throws IOException {
        try (OutputStream out = new FileOutputStream(destino.toFile())) {
            Document doc = new Document(PageSize.LETTER.rotate(), 36, 36, 40, 40);
            PdfWriter w = PdfWriter.getInstance(doc, out);
            w.setPageEvent(new PiePagina());
            doc.open();
            encabezado(doc, "Informe de actividades de tutoría", "Periodo: " + periodo(inf.desde(), inf.hasta()));

            ResumenGeneral r = inf.resumen();
            doc.add(seccion("Resumen general"));
            PdfPTable cifras = new PdfPTable(5);
            cifras.setWidthPercentage(100);
            cifra(cifras, r.getEstudiantes(), "Estudiantes registrados");
            cifra(cifras, r.getTutores(), "Tutores registrados");
            cifra(cifras, r.getAsignacionesActivas(), "Asignaciones activas (de " + r.getAsignacionesTotales() + ")");
            cifra(cifras, r.getSesionesRealizadas(), "Sesiones realizadas");
            cifra(cifras, r.getSesionesPendientes(), "Sesiones pendientes");
            cifra(cifras, r.getSesionesCanceladas(), "Sesiones canceladas");
            cifra(cifras, r.getSeguimientos(), "Seguimientos registrados");
            cifra(cifras, r.getEstudiantesConAtencion(), "Estudiantes que requieren atención");
            cifra(cifras, r.getEstudiantes() - r.getAsignacionesActivas(), "Estudiantes sin tutor activo");
            cifra(cifras, porcentaje(r.getSesionesRealizadas(),
                    r.getSesionesRealizadas() + r.getSesionesPendientes() + r.getSesionesCanceladas()), "% de sesiones realizadas");
            doc.add(cifras);

            doc.add(seccion("Actividad por tutor"));
            PdfPTable t = tabla(new float[] {28, 22, 10, 10, 10, 10, 10},
                    "Tutor", "Especialidad", "Estudiantes", "Realizadas", "Pendientes", "Canceladas", "Seguimientos");
            for (ActividadTutor a : inf.actividad()) {
                celdas(t, a.getNombreTutor(), a.getEspecialidad(), n(a.getEstudiantesAsignados()),
                        n(a.getSesionesRealizadas()), n(a.getSesionesPendientes()), n(a.getSesionesCanceladas()),
                        n(a.getSeguimientos()));
            }
            vacio(t, inf.actividad().size(), 7);
            doc.add(t);

            doc.add(seccion("Estudiantes que requieren atención adicional"));
            PdfPTable at = tabla(new float[] {10, 22, 20, 12, 36},
                    "No. control", "Estudiante", "Tutor", "Último seguimiento", "Observaciones");
            for (Seguimiento sg : inf.atencion()) {
                celdas(at, sg.getNumControl(), sg.getNombreEstudiante(), sg.getNombreTutor(),
                        Formatos.fecha(sg.getFechaSesion()), sg.getObservaciones());
            }
            vacio(at, inf.atencion().size(), 5);
            doc.add(at);

            doc.add(seccion("Sesiones del periodo"));
            PdfPTable ts = tabla(new float[] {9, 6, 9, 20, 20, 26, 10},
                    "Fecha", "Hora", "No. control", "Estudiante", "Tutor", "Tema", "Estado");
            for (Sesion s : inf.sesiones()) {
                celdas(ts, Formatos.fecha(s.getFecha()), Formatos.hora(s.getHora()), s.getNumControl(),
                        s.getNombreEstudiante(), s.getNombreTutor(), s.getTema(), s.getEstado().getEtiqueta());
            }
            vacio(ts, inf.sesiones().size(), 7);
            doc.add(ts);

            doc.close();
        } catch (DocumentException e) {
            throw new IOException("No se pudo generar el PDF: " + e.getMessage(), e);
        }
    }

    // =====================================================================
    //  Historial de un estudiante
    // =====================================================================

    public void historial(Historial h, Path destino) throws IOException {
        try (OutputStream out = new FileOutputStream(destino.toFile())) {
            Document doc = new Document(PageSize.LETTER, 40, 40, 40, 40);
            PdfWriter w = PdfWriter.getInstance(doc, out);
            w.setPageEvent(new PiePagina());
            doc.open();
            Estudiante e = h.estudiante();
            encabezado(doc, "Historial de tutorías", e.getNumControl() + " · " + e.getNombreCompleto());

            doc.add(seccion("Datos del estudiante"));
            PdfPTable datos = new PdfPTable(new float[] {22, 28, 22, 28});
            datos.setWidthPercentage(100);
            dato(datos, "Número de control", e.getNumControl());
            dato(datos, "Nombre", e.getNombreCompleto());
            dato(datos, "Semestre / Grupo", e.getSemestre() + "° " + e.getGrupo());
            dato(datos, "Teléfono", e.getTelefono());
            dato(datos, "Tutor actual", h.asignacionActual().map(Asignacion::getNombreTutor).orElse("Sin tutor asignado"));
            dato(datos, "Asignado desde", h.asignacionActual().map(a -> Formatos.fecha(a.getFechaAsignacion())).orElse("—"));
            doc.add(datos);

            doc.add(seccion("Asignaciones"));
            PdfPTable ta = tabla(new float[] {45, 25, 30}, "Tutor", "Fecha de asignación", "Estado");
            for (Asignacion a : h.asignaciones()) {
                celdas(ta, a.getNombreTutor(), Formatos.fecha(a.getFechaAsignacion()), a.getEstado().getEtiqueta());
            }
            vacio(ta, h.asignaciones().size(), 3);
            doc.add(ta);

            doc.add(seccion("Sesiones"));
            PdfPTable ts = tabla(new float[] {14, 9, 27, 36, 14}, "Fecha", "Hora", "Tutor", "Tema", "Estado");
            for (Sesion s : h.sesiones()) {
                celdas(ts, Formatos.fecha(s.getFecha()), Formatos.hora(s.getHora()), s.getNombreTutor(),
                        s.getTema(), s.getEstado().getEtiqueta());
            }
            vacio(ts, h.sesiones().size(), 5);
            doc.add(ts);

            doc.add(seccion("Seguimiento (observaciones, acuerdos y avances)"));
            if (h.seguimientos().isEmpty()) {
                doc.add(new Paragraph("Sin seguimientos registrados.", F_PEQUENA));
            }
            for (Seguimiento sg : h.seguimientos()) {
                PdfPTable bloque = new PdfPTable(new float[] {20, 80});
                bloque.setWidthPercentage(100);
                bloque.setSpacingBefore(6);
                bloque.setKeepTogether(true);
                PdfPCell cab = new PdfPCell(new Phrase(Formatos.fecha(sg.getFechaSesion()) + "  ·  " + sg.getTemaSesion()
                        + "  ·  " + sg.getNombreTutor(), F_NEGRITA));
                cab.setColspan(2);
                cab.setBackgroundColor(GRIS_FONDO);
                cab.setPadding(6);
                cab.setBorderColor(GRIS_FONDO);
                bloque.addCell(cab);
                dato(bloque, "Observaciones", sg.getObservaciones());
                dato(bloque, "Acuerdos", sg.getAcuerdos());
                dato(bloque, "Avances", sg.getAvances());
                PdfPCell l = celdaEtiqueta("Requiere atención");
                bloque.addCell(l);
                PdfPCell v = new PdfPCell(new Phrase(sg.isRequiereAtencion() ? "Sí" : "No",
                        sg.isRequiereAtencion() ? F_ALERTA : F_NORMAL));
                estiloDato(v);
                bloque.addCell(v);
                doc.add(bloque);
            }
            doc.close();
        } catch (DocumentException ex) {
            throw new IOException("No se pudo generar el PDF: " + ex.getMessage(), ex);
        }
    }

    // =====================================================================
    //  Utilidades de formato
    // =====================================================================

    private void encabezado(Document doc, String titulo, String subtitulo) throws DocumentException {
        Paragraph escuela = new Paragraph(ESCUELA.toUpperCase(), new Font(Font.HELVETICA, 9, Font.BOLD, GRIS_TEXTO));
        doc.add(escuela);
        doc.add(new Paragraph(SISTEMA, F_PEQUENA));
        Paragraph t = new Paragraph(titulo, F_TITULO);
        t.setSpacingBefore(10);
        doc.add(t);
        doc.add(new Paragraph(subtitulo, F_NEGRITA));
        Paragraph meta = new Paragraph("Generado el " + Formatos.fechaHora(LocalDateTime.now())
                + " por " + generadoPor + ".", F_PEQUENA);
        meta.setSpacingAfter(4);
        doc.add(meta);
        PdfPTable linea = new PdfPTable(1);
        linea.setWidthPercentage(100);
        PdfPCell c = new PdfPCell();
        c.setBorder(Rectangle.BOTTOM);
        c.setBorderColor(AZUL);
        c.setBorderWidth(1.5f);
        c.setFixedHeight(2);
        linea.addCell(c);
        doc.add(linea);
    }

    private Paragraph seccion(String texto) {
        Paragraph p = new Paragraph(texto, F_SUBTITULO);
        p.setSpacingBefore(14);
        p.setSpacingAfter(6);
        return p;
    }

    private PdfPTable tabla(float[] anchos, String... encabezados) {
        PdfPTable t = new PdfPTable(anchos);
        t.setWidthPercentage(100);
        t.setHeaderRows(1);
        for (String e : encabezados) {
            PdfPCell c = new PdfPCell(new Phrase(e, F_ENCABEZADO));
            c.setBackgroundColor(AZUL);
            c.setPadding(5);
            c.setBorderColor(AZUL);
            t.addCell(c);
        }
        return t;
    }

    private void celdas(PdfPTable t, String... valores) {
        boolean par = (t.getRows().size() % 2) == 0;
        for (String v : valores) {
            PdfPCell c = new PdfPCell(new Phrase(v == null ? "" : v, F_NORMAL));
            c.setPadding(4.5f);
            c.setBorderColor(new Color(0xE5, 0xE7, 0xEB));
            if (par) {
                c.setBackgroundColor(new Color(0xFA, 0xFB, 0xFD));
            }
            t.addCell(c);
        }
    }

    private void vacio(PdfPTable t, int filas, int columnas) {
        if (filas == 0) {
            PdfPCell c = new PdfPCell(new Phrase("Sin registros.", F_PEQUENA));
            c.setColspan(columnas);
            c.setPadding(6);
            c.setHorizontalAlignment(Element.ALIGN_CENTER);
            c.setBorderColor(new Color(0xE5, 0xE7, 0xEB));
            t.addCell(c);
        }
    }

    private void cifra(PdfPTable t, int valor, String etiqueta) {
        PdfPCell c = new PdfPCell();
        c.setBackgroundColor(GRIS_FONDO);
        c.setBorderColor(Color.WHITE);
        c.setBorderWidth(3);
        c.setPadding(8);
        Paragraph p = new Paragraph(String.valueOf(valor), F_CIFRA);
        c.addElement(p);
        c.addElement(new Paragraph(etiqueta, F_PEQUENA));
        t.addCell(c);
    }

    private void dato(PdfPTable t, String etiqueta, String valor) {
        t.addCell(celdaEtiqueta(etiqueta));
        PdfPCell v = new PdfPCell(new Phrase(valor == null ? "" : valor, F_NORMAL));
        estiloDato(v);
        t.addCell(v);
    }

    private PdfPCell celdaEtiqueta(String etiqueta) {
        PdfPCell l = new PdfPCell(new Phrase(etiqueta, F_NEGRITA));
        l.setPadding(5);
        l.setBorderColor(new Color(0xE5, 0xE7, 0xEB));
        return l;
    }

    private void estiloDato(PdfPCell v) {
        v.setPadding(5);
        v.setBorderColor(new Color(0xE5, 0xE7, 0xEB));
    }

    private static String n(int valor) {
        return String.valueOf(valor);
    }

    private static int porcentaje(int parte, int total) {
        return total == 0 ? 0 : Math.round(parte * 100f / total);
    }

    public static String periodo(LocalDate desde, LocalDate hasta) {
        if (desde == null && hasta == null) {
            return "todo el registro";
        }
        if (desde == null) {
            return "hasta el " + Formatos.fecha(hasta);
        }
        if (hasta == null) {
            return "desde el " + Formatos.fecha(desde);
        }
        return Formatos.fecha(desde) + " al " + Formatos.fecha(hasta);
    }

    /** Número de página y nombre del sistema al pie de cada hoja. */
    private static class PiePagina extends PdfPageEventHelper {
        @Override
        public void onEndPage(PdfWriter writer, Document document) {
            PdfPTable pie = new PdfPTable(2);
            pie.setTotalWidth(document.right() - document.left());
            PdfPCell izq = new PdfPCell(new Phrase(SISTEMA, F_PEQUENA));
            izq.setBorder(Rectangle.TOP);
            izq.setBorderColor(new Color(0xE5, 0xE7, 0xEB));
            PdfPCell der = new PdfPCell(new Phrase(new Chunk("Página " + writer.getPageNumber(), F_PEQUENA)));
            der.setBorder(Rectangle.TOP);
            der.setBorderColor(new Color(0xE5, 0xE7, 0xEB));
            der.setHorizontalAlignment(Element.ALIGN_RIGHT);
            pie.addCell(izq);
            pie.addCell(der);
            pie.writeSelectedRows(0, -1, document.left(), document.bottom() - 10, writer.getDirectContent());
        }
    }
}
