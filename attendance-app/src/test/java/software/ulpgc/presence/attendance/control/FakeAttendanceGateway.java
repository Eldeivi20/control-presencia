package software.ulpgc.presence.attendance.control;

import software.ulpgc.presence.client.AttendanceGateway;
import software.ulpgc.presence.client.model.ClockEvent;
import software.ulpgc.presence.client.model.ClockEventOrigin;
import software.ulpgc.presence.client.model.ClockEventType;
import software.ulpgc.presence.client.model.CurrentPresence;
import software.ulpgc.presence.client.model.Employee;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

class FakeAttendanceGateway implements AttendanceGateway {
    static final LocalDateTime NOW = LocalDateTime.of(2026, 11, 25, 10, 0);
    static final Employee OFFICE_WORKER = new Employee("EMP-001", "Oficinista de prueba", "Oficina central");

    final List<ClockEvent> registered = new ArrayList<>();
    private Optional<RuntimeException> failure = Optional.empty();

    void failWith(RuntimeException exception) {
        failure = Optional.of(exception);
    }

    @Override
    public boolean isBackendAvailable() {
        return failure.isEmpty();
    }

    @Override
    public List<Employee> employees() {
        failIfRequested();
        return List.of(OFFICE_WORKER);
    }

    @Override
    public ClockEvent clock(String employeeId, ClockEventType type, ClockEventOrigin origin) {
        return clockAt(employeeId, type, origin, NOW);
    }

    @Override
    public ClockEvent clockAt(String employeeId, ClockEventType type, ClockEventOrigin origin, LocalDateTime occurredAt) {
        failIfRequested();
        ClockEvent event = new ClockEvent("event-" + (registered.size() + 1), employeeId, occurredAt, type, origin);
        registered.add(event);
        return event;
    }

    @Override
    public CurrentPresence currentPresenceOf(String employeeId) {
        failIfRequested();
        Optional<ClockEvent> openClockIn = registered.stream()
                .reduce((previous, next) -> next)
                .filter(last -> last.type() == ClockEventType.CLOCK_IN);
        return new CurrentPresence(OFFICE_WORKER, openClockIn.isPresent(), openClockIn.map(ClockEvent::occurredAt).orElse(null), null);
    }

    private void failIfRequested() {
        failure.ifPresent(exception -> {
            throw exception;
        });
    }
}
