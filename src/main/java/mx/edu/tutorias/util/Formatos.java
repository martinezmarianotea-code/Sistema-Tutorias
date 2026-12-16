package mx.edu.tutorias.util;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Formatos de fecha y hora en español de México. */
public final class Formatos {

    public static final Locale ES_MX = Locale.forLanguageTag("es-MX");
    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy", ES_MX);
    private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm", ES_MX);
    private static final DateTimeFormatter FECHA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm", ES_MX);
    private static final DateTimeFormatter LARGA = DateTimeFormatter.ofPattern("EEEE d 'de' MMMM 'de' yyyy", ES_MX);

    private Formatos() {
    }

    public static String fecha(LocalDate f) {
        return f == null ? "" : FECHA.format(f);
    }

    public static String hora(LocalTime h) {
        return h == null ? "" : HORA.format(h);
    }

    public static String fechaHora(LocalDateTime f) {
        return f == null ? "" : FECHA_HORA.format(f);
    }

    /** Ejemplo: "Jueves 10 de diciembre de 2026". */
    public static String fechaLarga(LocalDate f) {
        String s = LARGA.format(f);
        return Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }
}
