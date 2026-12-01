package software.ulpgc.presence.application.fakes;

import software.ulpgc.presence.application.port.out.ClockEventStore;
import software.ulpgc.presence.domain.model.attendance.ClockEvent;
import software.ulpgc.presence.domain.model.employee.EmployeeId;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class InMemoryClockEventStore implements ClockEventStore {
    private final List<ClockEvent> events = new ArrayList<>();

    @Override
    public void append(ClockEvent event) {
        events.add(event);
    }

    @Override
    public List<ClockEvent> eventsOf(EmployeeId employeeId) {
        return events.stream()
                .filter(event -> event.employeeId().equals(employeeId))
                .sorted(Comparator.comparing(ClockEvent::occurredAt))
                .toList();
    }

    public int size() {
        return events.size();
    }
}
