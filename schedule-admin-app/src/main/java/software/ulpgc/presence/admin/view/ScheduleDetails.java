package software.ulpgc.presence.admin.view;

import software.ulpgc.presence.client.model.Guard;
import software.ulpgc.presence.client.model.RotationDay;
import software.ulpgc.presence.client.model.Schedule;
import software.ulpgc.presence.client.model.Slot;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static software.ulpgc.presence.admin.view.AdministrationTexts.capitalized;
import static software.ulpgc.presence.admin.view.AdministrationTexts.weekdayOf;
import static software.ulpgc.presence.desktop.view.SpanishTexts.dateOf;
import static software.ulpgc.presence.desktop.view.SpanishTexts.timeOf;

public final class ScheduleDetails {
    private static final int DAYS_PER_WEEK = 7;
    private static final int SHORTEST_RANGE_OF_DAYS = 3;

    private ScheduleDetails() {
    }

    public static String of(Schedule schedule) {
        return switch (schedule.type()) {
            case CONTINUOUS, SPLIT -> weeklyDetailOf(schedule);
            case ROTATING_SHIFTS -> cycleDetailOf(schedule);
            case ON_CALL -> guardsDetailOf(schedule);
        };
    }

    private static String weeklyDetailOf(Schedule schedule) {
        return capitalized(daysOf(schedule.workingDays())) + ", " + enumerationOf(schedule.slots().stream().map(ScheduleDetails::slotOf).toList());
    }

    private static String daysOf(List<DayOfWeek> workingDays) {
        List<DayOfWeek> days = workingDays.stream().sorted().distinct().toList();
        if (days.size() == DAYS_PER_WEEK) return "todos los días";
        if (days.size() >= SHORTEST_RANGE_OF_DAYS && areConsecutive(days))
            return "de " + weekdayOf(days.getFirst()) + " a " + weekdayOf(days.getLast());
        return enumerationOf(days.stream().map(AdministrationTexts::weekdayOf).toList());
    }

    private static boolean areConsecutive(List<DayOfWeek> sortedDays) {
        return sortedDays.getLast().getValue() - sortedDays.getFirst().getValue() == sortedDays.size() - 1;
    }

    private static String slotOf(Slot slot) {
        return "de " + timeOf(slot.start()) + " a " + timeOf(slot.end());
    }

    private static String cycleDetailOf(Schedule schedule) {
        List<RotationDay> cycle = schedule.cycle();
        return "Ciclo de " + countOf(cycle.size(), "día", "días") + " desde el " + dateOf(schedule.cycleStart()) + ": "
                + enumerationOf(stretchesOf(cycle).stream().map(ScheduleDetails::stretchOf).toList());
    }

    private static List<Stretch> stretchesOf(List<RotationDay> cycle) {
        List<Stretch> stretches = new ArrayList<>();
        for (RotationDay day : cycle) {
            if (!stretches.isEmpty() && stretches.getLast().day().equals(day)) stretches.add(stretches.removeLast().oneDayLonger());
            else stretches.add(new Stretch(day, 1));
        }
        return stretches;
    }

    private static String stretchOf(Stretch stretch) {
        String day = rotationDayOf(stretch.day());
        return stretch.days() == 1 ? day : stretch.days() + " de " + day;
    }

    private static String rotationDayOf(RotationDay day) {
        return day.rest() ? "descanso" : day.name() + " (" + timeOf(day.start()) + " a " + timeOf(day.end()) + ")";
    }

    private static String guardsDetailOf(Schedule schedule) {
        List<LocalDate> dates = schedule.guards().stream().map(Guard::date).sorted().toList();
        String guards = countOf(dates.size(), "guardia", "guardias");
        return dates.getFirst().equals(dates.getLast())
                ? guards + " el " + dateOf(dates.getFirst())
                : guards + " del " + dateOf(dates.getFirst()) + " al " + dateOf(dates.getLast());
    }

    private static String countOf(int amount, String singular, String plural) {
        return amount + " " + (amount == 1 ? singular : plural);
    }

    private static String enumerationOf(List<String> items) {
        if (items.size() < 2) return String.join("", items);
        return String.join(", ", items.subList(0, items.size() - 1)) + " y " + items.getLast();
    }

    private record Stretch(RotationDay day, int days) {
        Stretch oneDayLonger() {
            return new Stretch(day, days + 1);
        }
    }
}
