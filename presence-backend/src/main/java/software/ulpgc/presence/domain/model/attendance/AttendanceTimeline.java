package software.ulpgc.presence.domain.model.attendance;

import software.ulpgc.presence.domain.exceptions.ClockEventOfAnotherEmployeeException;
import software.ulpgc.presence.domain.model.employee.EmployeeId;
import software.ulpgc.presence.domain.model.time.TimeInterval;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import static software.ulpgc.presence.domain.model.RequiredValues.requirePresent;

public record AttendanceTimeline(EmployeeId employeeId, List<ClockEvent> events) {
    public AttendanceTimeline {
        employeeId = requirePresent(employeeId, "timeline employee id");
        events = List.copyOf(requirePresent(events, "timeline clock events"));
        requireEventsOf(employeeId, events);
        requireCoherentSequence(events);
    }

    public static AttendanceTimeline empty(EmployeeId employeeId) {
        return new AttendanceTimeline(employeeId, List.of());
    }

    public AttendanceTimeline append(ClockEvent nextEvent) {
        requirePresent(nextEvent, "next clock event");
        return new AttendanceTimeline(employeeId, Stream.concat(events.stream(), Stream.of(nextEvent)).toList());
    }

    public Optional<ClockEvent> lastEvent() {
        return events.isEmpty() ? Optional.empty() : Optional.of(events.getLast());
    }

    public boolean isClockedIn() {
        return openClockIn().isPresent();
    }

    public Optional<LocalDateTime> openClockIn() {
        return lastEvent()
                .filter(ClockEvent::isClockIn)
                .map(ClockEvent::occurredAt);
    }

    public List<TimeInterval> workedIntervals() {
        return IntStream.range(0, events.size() / 2)
                .mapToObj(pairIndex -> new TimeInterval(
                        events.get(2 * pairIndex).occurredAt(),
                        events.get(2 * pairIndex + 1).occurredAt()))
                .toList();
    }

    private static void requireEventsOf(EmployeeId employeeId, List<ClockEvent> events) {
        Optional<EmployeeId> anotherEmployee = events.stream()
                .map(ClockEvent::employeeId)
                .filter(eventEmployee -> !eventEmployee.equals(employeeId))
                .findFirst();
        if (anotherEmployee.isPresent()) throw new ClockEventOfAnotherEmployeeException(employeeId, anotherEmployee.get());
    }

    private static void requireCoherentSequence(List<ClockEvent> events) {
        IntStream.range(0, events.size())
                .forEach(index -> ClockingRules.requireCanFollow(eventBefore(index, events), events.get(index)));
    }

    private static Optional<ClockEvent> eventBefore(int index, List<ClockEvent> events) {
        return index == 0 ? Optional.empty() : Optional.of(events.get(index - 1));
    }
}
