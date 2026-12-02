package software.ulpgc.presence.infrastructure.http.json;

import software.ulpgc.presence.application.port.in.CurrentPresence;
import software.ulpgc.presence.infrastructure.http.HttpValues;

public record CurrentPresenceJson(EmployeeJson employee, boolean clockedIn, String clockedInSince, DailyAttendanceJson currentWorkday) {
    public static CurrentPresenceJson from(CurrentPresence presence) {
        return new CurrentPresenceJson(
                EmployeeJson.from(presence.employee()),
                presence.isClockedIn(),
                presence.clockedInSince().map(HttpValues::text).orElse(null),
                presence.currentWorkday().map(DailyAttendanceJson::from).orElse(null));
    }
}
