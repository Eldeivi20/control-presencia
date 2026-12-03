package software.ulpgc.presence.client.http;

import java.time.LocalDate;

record AssignmentPayload(String scheduleId, LocalDate from, LocalDate to) {
}
