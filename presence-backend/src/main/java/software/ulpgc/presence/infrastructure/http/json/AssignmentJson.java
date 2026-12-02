package software.ulpgc.presence.infrastructure.http.json;

import software.ulpgc.presence.domain.model.schedule.ScheduleAssignment;

public record AssignmentJson(String employeeId, String scheduleId, String from, String to) {
    public static AssignmentJson from(ScheduleAssignment assignment) {
        return new AssignmentJson(
                assignment.employeeId().value(),
                assignment.scheduleId().value(),
                assignment.period().start().toString(),
                assignment.period().end().toString());
    }
}
