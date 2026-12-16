package mx.edu.tutorias.vista.componentes;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Calendar;
import java.util.Date;
import javax.swing.JSpinner;
import javax.swing.SpinnerDateModel;

/** Selector de hora (HH:mm, formato de 24 horas) que trabaja con LocalTime. */
public class CampoHora extends JSpinner {

    public CampoHora(LocalTime inicial) {
        super(new SpinnerDateModel(aDate(inicial), null, null, Calendar.MINUTE));
        DateEditor editor = new DateEditor(this, "HH:mm");
        editor.getTextField().setColumns(5);
        setEditor(editor);
    }

    public LocalTime getHora() {
        try {
            commitEdit();
        } catch (java.text.ParseException e) {
            // Se conserva el último valor válido.
        }
        Date d = (Date) getValue();
        return d.toInstant().atZone(ZoneId.systemDefault()).toLocalTime().withSecond(0).withNano(0);
    }

    public void setHora(LocalTime hora) {
        setValue(aDate(hora));
    }

    private static Date aDate(LocalTime h) {
        return Date.from(h.atDate(LocalDate.now()).atZone(ZoneId.systemDefault()).toInstant());
    }
}
