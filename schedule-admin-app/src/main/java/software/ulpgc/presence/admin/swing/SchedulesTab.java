package software.ulpgc.presence.admin.swing;

import software.ulpgc.presence.admin.view.AdministrationTexts;
import software.ulpgc.presence.admin.view.ScheduleDraft;
import software.ulpgc.presence.admin.view.ScheduleForm;
import software.ulpgc.presence.admin.view.SchedulesTable;
import software.ulpgc.presence.client.model.ScheduleType;
import software.ulpgc.presence.desktop.swing.DateField;
import software.ulpgc.presence.desktop.swing.ItemSelector;

import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import static software.ulpgc.presence.admin.swing.FormGrid.hint;
import static software.ulpgc.presence.admin.view.AdministrationTexts.capitalized;
import static software.ulpgc.presence.admin.view.AdministrationTexts.weekdayOf;

class SchedulesTab extends AdministrationTab implements ScheduleForm {
    private static final String WEEKLY_DETAILS = "weekly";
    private static final String ROTATION_DETAILS = "rotation";
    private static final String GUARD_DETAILS = "guards";
    private static final DayOfWeek LAST_USUAL_WORKING_DAY = DayOfWeek.FRIDAY;
    private static final int TEXT_AREA_ROWS = 4;
    private static final int TEXT_AREA_COLUMNS = 28;

    private final ItemSelector<ScheduleType> type = new ItemSelector<>(ScheduleType::name, AdministrationTexts::scheduleTypeOf);
    private final JTextField code = new JTextField(18);
    private final JTextField name = new JTextField(36);
    private final Map<DayOfWeek, JCheckBox> workingDays = new EnumMap<>(DayOfWeek.class);
    private final JTextField slots = new JTextField(24);
    private final DateField cycleStart = new DateField(LocalDate.now());
    private final JTextArea cycle = new JTextArea(TEXT_AREA_ROWS, TEXT_AREA_COLUMNS);
    private final JTextArea guards = new JTextArea(TEXT_AREA_ROWS, TEXT_AREA_COLUMNS);
    private final CardLayout detailsLayout = new CardLayout();
    private final JPanel details = new JPanel(detailsLayout);

    SchedulesTab() {
        super("Definir horario", "Horarios definidos", SchedulesTable.COLUMNS);
        Arrays.stream(DayOfWeek.values()).forEach(day -> workingDays.put(day, new JCheckBox(capitalized(weekdayOf(day)), isUsualWorkingDay(day))));
        type.showItems(List.of(ScheduleType.values()));
        type.addActionListener(event -> showDetailsOfSelectedType());
        FormGrid identity = new FormGrid()
                .withRow("Tipo:", type)
                .withRow("Código:", code, hint("Identificador único, como shop-split"))
                .withRow("Nombre:", name);
        FormGrid weekly = new FormGrid()
                .withRow("Días de trabajo:", workingDays.values().toArray(JComponent[]::new))
                .withRow("Tramos:", slots, hint("Cada tramo como 08:00-15:00; en el horario partido, sepáralos con comas: 10:00-14:00, 17:00-21:00"));
        FormGrid rotation = new FormGrid()
                .withRow("Inicio del ciclo:", cycleStart)
                .withRow("Ciclo:", new JScrollPane(cycle), hint("Un día por línea y en orden: un turno como «Mañana 07:00-15:00» o «Descanso»"));
        FormGrid onCall = new FormGrid()
                .withRow("Guardias:", new JScrollPane(guards), hint("Una guardia por línea, como «28/11/2026 08:00-08:00»; si empieza y acaba a la misma hora, dura 24 horas"));
        FormGrid.alignLabelsOf(identity, weekly, rotation, onCall);
        details.add(atTheTop(weekly), WEEKLY_DETAILS);
        details.add(atTheTop(rotation), ROTATION_DETAILS);
        details.add(atTheTop(onCall), GUARD_DETAILS);
        addForm("Nuevo horario", identity, details);
        showDetailsOfSelectedType();
    }

    @Override
    public ScheduleDraft scheduleDraft() {
        return new ScheduleDraft(selectedType(), code.getText(), name.getText(), checkedWorkingDays(), slots.getText(),
                cycleStart.selectedDay(), cycle.getText(), guards.getText());
    }

    private ScheduleType selectedType() {
        return type.selectedItem().orElseThrow();
    }

    private List<DayOfWeek> checkedWorkingDays() {
        return workingDays.entrySet().stream()
                .filter(day -> day.getValue().isSelected())
                .map(Map.Entry::getKey)
                .toList();
    }

    private void showDetailsOfSelectedType() {
        detailsLayout.show(details, detailsOf(selectedType()));
    }

    private static String detailsOf(ScheduleType type) {
        return switch (type) {
            case CONTINUOUS, SPLIT -> WEEKLY_DETAILS;
            case ROTATING_SHIFTS -> ROTATION_DETAILS;
            case ON_CALL -> GUARD_DETAILS;
        };
    }

    private static boolean isUsualWorkingDay(DayOfWeek day) {
        return day.compareTo(LAST_USUAL_WORKING_DAY) <= 0;
    }

    private static JPanel atTheTop(JComponent content) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(content, BorderLayout.NORTH);
        return panel;
    }
}
