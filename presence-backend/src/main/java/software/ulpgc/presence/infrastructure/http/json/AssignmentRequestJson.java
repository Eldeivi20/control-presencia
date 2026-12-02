package software.ulpgc.presence.infrastructure.http.json;

import software.ulpgc.presence.domain.model.employee.EmployeeId;
import software.ulpgc.presence.domain.model.schedule.ScheduleAssignment;
import software.ulpgc.presence.domain.model.schedule.ScheduleId;
import software.ulpgc.presence.domain.model.time.DateRange;
import software.ulpgc.presence.infrastructure.http.HttpValues;

public record AssignmentRequestJson(String scheduleId, String from, String to) {
    public ScheduleAssignment toAssignmentOf(EmployeeId employeeId) {
        return new ScheduleAssignment(
                employeeId,
                new ScheduleId(scheduleId),
                new DateRange(HttpValues.date(from, "from"), HttpValues.date(to, "to")));
    }
}
