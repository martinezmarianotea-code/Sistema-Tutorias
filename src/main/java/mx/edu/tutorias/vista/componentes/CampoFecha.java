package mx.edu.tutorias.vista.componentes;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Calendar;
import java.util.Date;
import javax.swing.JSpinner;
import javax.swing.SpinnerDateModel;

/** Selector de fecha (dd/MM/aaaa) basado en JSpinner, que trabaja con LocalDate. */
public class CampoFecha extends JSpinner {

    public CampoFecha() {
        this(LocalDate.now());
    }

    public CampoFecha(LocalDate inicial) {
        super(new SpinnerDateModel(aDate(inicial), null, null, Calendar.DAY_OF_MONTH));
        DateEditor editor = new DateEditor(this, "dd/MM/yyyy");
        editor.getTextField().setColumns(9);
        setEditor(editor);
    }

    public LocalDate getFecha() {
        try {
            commitEdit();
        } catch (java.text.ParseException e) {
            // Si el texto escrito no es válido se conserva el último valor correcto.
        }
        Date d = (Date) getValue();
        return d.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }

    public void setFecha(LocalDate fecha) {
        setValue(aDate(fecha == null ? LocalDate.now() : fecha));
    }

    private static Date aDate(LocalDate f) {
        return Date.from(f.atStartOfDay(ZoneId.systemDefault()).toInstant());
    }
}
