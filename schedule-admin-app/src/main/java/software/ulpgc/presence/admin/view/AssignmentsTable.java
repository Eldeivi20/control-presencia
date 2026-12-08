package software.ulpgc.presence.admin.view;

import software.ulpgc.presence.client.model.Assignment;
import software.ulpgc.presence.client.model.Schedule;
import software.ulpgc.presence.desktop.view.ResultRow;
import software.ulpgc.presence.desktop.view.ResultTable;
import software.ulpgc.presence.desktop.view.Tone;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static software.ulpgc.presence.desktop.view.SpanishTexts.dateOf;

public final class AssignmentsTable {
    public static final List<String> COLUMNS = List.of("Horario", "Desde", "Hasta", "Situación");

    private AssignmentsTable() {
    }

    public static ResultTable of(List<Assignment> assignments, List<Schedule> schedules, LocalDate today) {
        Map<String, String> scheduleLabels = schedules.stream().collect(Collectors.toMap(Schedule::id, AdministrationTexts::scheduleOf));
        return new ResultTable(COLUMNS, assignments.stream()
                .sorted(Comparator.comparing(Assignment::from))
                .map(assignment -> rowOf(assignment, scheduleLabels.getOrDefault(assignment.scheduleId(), assignment.scheduleId()), today))
                .toList());
    }

    private static ResultRow rowOf(Assignment assignment, String scheduleLabel, LocalDate today) {
        Situation situation = Situation.of(assignment, today);
        return new ResultRow(List.of(scheduleLabel, dateOf(assignment.from()), dateOf(assignment.to()), situation.label), situation.tone);
    }

    private enum Situation {
        NOT_STARTED("Pendiente de empezar", Tone.NEUTRAL),
        IN_FORCE("En vigor", Tone.POSITIVE),
        FINISHED("Terminada", Tone.NEUTRAL);

        private final String label;
        private final Tone tone;

        Situation(String label, Tone tone) {
            this.label = label;
            this.tone = tone;
        }

        static Situation of(Assignment assignment, LocalDate today) {
            if (today.isBefore(assignment.from())) return NOT_STARTED;
            if (today.isAfter(assignment.to())) return FINISHED;
            return IN_FORCE;
        }
    }
}
