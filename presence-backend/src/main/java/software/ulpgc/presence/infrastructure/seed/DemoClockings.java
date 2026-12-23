package software.ulpgc.presence.infrastructure.seed;

import software.ulpgc.presence.application.port.in.ClockEventRequest;
import software.ulpgc.presence.domain.model.attendance.ClockEventOrigin;
import software.ulpgc.presence.domain.model.attendance.ClockEventType;
import software.ulpgc.presence.domain.model.employee.EmployeeId;
import software.ulpgc.presence.domain.model.schedule.ExpectedWorkday;
import software.ulpgc.presence.domain.model.schedule.ExpectedWorkdays;
import software.ulpgc.presence.domain.model.time.TimeInterval;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.IntStream;
import java.util.stream.Stream;

final class DemoClockings {
    private DemoClockings() {
    }

    static List<ClockEventRequest> ofRecentDays(EmployeeId employeeId, ExpectedWorkdays expectations, int days, LocalDateTime now) {
        LocalDate today = now.toLocalDate();
        return IntStream.iterate(days, daysAgo -> daysAgo >= 1, daysAgo -> daysAgo - 1)
                .boxed()
                .flatMap(daysAgo -> clockingsOf(employeeId, expectations.on(today.minusDays(daysAgo)), DemoBehaviour.forDaysAgo(daysAgo)))
                .filter(request -> !request.occurredAt().orElseThrow().isAfter(now))
                .toList();
    }

    private static Stream<ClockEventRequest> clockingsOf(EmployeeId employeeId, ExpectedWorkday workday, DemoBehaviour behaviour) {
        if (!behaviour.showsUp()) return Stream.empty();
        List<TimeInterval> slots = workday.intervals();
        return IntStream.range(0, slots.size())
                .boxed()
                .flatMap(index -> Stream.of(
                        request(employeeId, ClockEventType.CLOCK_IN, behaviour.arrivalAt(slots.get(index), index == 0)),
                        request(employeeId, ClockEventType.CLOCK_OUT, behaviour.departureAt(slots.get(index), index == slots.size() - 1))));
    }

    private static ClockEventRequest request(EmployeeId employeeId, ClockEventType type, LocalDateTime occurredAt) {
        return ClockEventRequest.atTime(occurredAt, employeeId, type, ClockEventOrigin.INITIAL_DATA);
    }
}
