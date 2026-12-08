package software.ulpgc.presence.desktop.swing;

import javax.swing.JSpinner;
import javax.swing.SpinnerDateModel;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Calendar;
import java.util.Date;

public class DateField extends JSpinner {
    private static final String PATTERN = "dd/MM/yyyy";
    private static final int VISIBLE_CHARACTERS = 8;

    public DateField(LocalDate initialDay) {
        super(new SpinnerDateModel(dateOf(initialDay), null, null, Calendar.DAY_OF_MONTH));
        DateEditor editor = new DateEditor(this, PATTERN);
        editor.getTextField().setColumns(VISIBLE_CHARACTERS);
        setEditor(editor);
    }

    public LocalDate selectedDay() {
        return LocalDate.ofInstant(((Date) getValue()).toInstant(), ZoneId.systemDefault());
    }

    private static Date dateOf(LocalDate day) {
        return Date.from(day.atStartOfDay(ZoneId.systemDefault()).toInstant());
    }
}
