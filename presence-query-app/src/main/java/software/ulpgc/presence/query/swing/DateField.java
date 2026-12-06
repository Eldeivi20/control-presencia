package software.ulpgc.presence.query.swing;

import software.ulpgc.presence.query.view.DaySelection;

import javax.swing.JSpinner;
import javax.swing.SpinnerDateModel;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Calendar;
import java.util.Date;

class DateField extends JSpinner implements DaySelection {
    private static final String PATTERN = "dd/MM/yyyy";
    private static final int VISIBLE_CHARACTERS = 8;

    DateField(LocalDate initialDay) {
        super(new SpinnerDateModel(dateOf(initialDay), null, null, Calendar.DAY_OF_MONTH));
        DateEditor editor = new DateEditor(this, PATTERN);
        editor.getTextField().setColumns(VISIBLE_CHARACTERS);
        setEditor(editor);
    }

    @Override
    public LocalDate selectedDay() {
        return LocalDate.ofInstant(((Date) getValue()).toInstant(), ZoneId.systemDefault());
    }

    private static Date dateOf(LocalDate day) {
        return Date.from(day.atStartOfDay(ZoneId.systemDefault()).toInstant());
    }
}
