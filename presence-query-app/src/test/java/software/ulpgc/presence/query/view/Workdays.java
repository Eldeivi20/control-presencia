package software.ulpgc.presence.query.view;

import software.ulpgc.presence.client.model.DailyAttendance;
import software.ulpgc.presence.client.model.DailyStatus;
import software.ulpgc.presence.client.model.Employee;
import software.ulpgc.presence.client.model.Incident;
import software.ulpgc.presence.client.model.IncidentType;
import software.ulpgc.presence.client.model.Interval;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

final class Workdays {
    static final LocalDate WEDNESDAY = LocalDate.of(2026, 11, 25);
    static final Employee OFFICE_WORKER = new Employee("EMP-001", "Oficinista de prueba", "Oficina central");
    static final Employee UNASSIGNED_WORKER = new Employee("EMP-005", "Persona sin horario asignado", "Oficina central");
    static final Incident LATE_ARRIVAL = new Incident("EMP-001", WEDNESDAY, IncidentType.LATE_ARRIVAL, 18);

    private Workdays() {
    }

    static Interval slot(int startHour, int startMinute, int endHour, int endMinute) {
        return new Interval(WEDNESDAY.atTime(startHour, startMinute), WEDNESDAY.atTime(endHour, endMinute));
    }

    static DailyAttendance lateArrival() {
        return new DailyAttendance("EMP-001", WEDNESDAY, DailyStatus.WITH_INCIDENTS, null, List.of(slot(8, 0, 15, 0)), List.of(slot(8, 18, 15, 2)),
                null, 420, 404, -16, List.of(LATE_ARRIVAL));
    }

    static DailyAttendance holiday(String name) {
        return new DailyAttendance("EMP-001", WEDNESDAY, DailyStatus.HOLIDAY, name, List.of(), List.of(), null, 0, 0, 0, List.of());
    }

    static DailyAttendance stillInsideSince(LocalDateTime since, List<Interval> closedSlots) {
        return new DailyAttendance("EMP-001", WEDNESDAY, DailyStatus.PRESENT, null, List.of(slot(8, 0, 15, 0)), closedSlots,
                since, 420, 240, -180, List.of());
    }
}
