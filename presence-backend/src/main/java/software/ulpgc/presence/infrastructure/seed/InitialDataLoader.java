package software.ulpgc.presence.infrastructure.seed;

import software.ulpgc.presence.application.port.in.AssignScheduleUseCase;
import software.ulpgc.presence.application.port.in.DefineScheduleUseCase;
import software.ulpgc.presence.application.port.in.ListEmployeesUseCase;
import software.ulpgc.presence.application.port.in.RegisterClockEventUseCase;
import software.ulpgc.presence.application.port.in.RegisterEmployeeUseCase;
import software.ulpgc.presence.application.port.out.TimeProvider;

import java.time.LocalDateTime;

import static software.ulpgc.presence.domain.model.RequiredValues.requirePresent;

public class InitialDataLoader {
    private static final int DAYS_OF_RECENT_CLOCKINGS = 14;

    private final ListEmployeesUseCase listEmployees;
    private final RegisterEmployeeUseCase registerEmployee;
    private final DefineScheduleUseCase defineSchedule;
    private final AssignScheduleUseCase assignSchedule;
    private final RegisterClockEventUseCase registerClockEvent;
    private final TimeProvider timeProvider;

    public InitialDataLoader(ListEmployeesUseCase listEmployees,
                             RegisterEmployeeUseCase registerEmployee,
                             DefineScheduleUseCase defineSchedule,
                             AssignScheduleUseCase assignSchedule,
                             RegisterClockEventUseCase registerClockEvent,
                             TimeProvider timeProvider) {
        this.listEmployees = requirePresent(listEmployees, "list employees use case");
        this.registerEmployee = requirePresent(registerEmployee, "register employee use case");
        this.defineSchedule = requirePresent(defineSchedule, "define schedule use case");
        this.assignSchedule = requirePresent(assignSchedule, "assign schedule use case");
        this.registerClockEvent = requirePresent(registerClockEvent, "register clock event use case");
        this.timeProvider = requirePresent(timeProvider, "time provider");
    }

    public boolean loadIfEmpty() {
        if (!listEmployees.listEmployees().isEmpty()) return false;
        load(InitialData.relativeTo(timeProvider.now().toLocalDate()));
        return true;
    }

    private void load(InitialData data) {
        data.employees().forEach(registerEmployee::register);
        data.schedules().forEach(defineSchedule::define);
        data.assignments().forEach(assignSchedule::assign);
        LocalDateTime now = timeProvider.now();
        data.assignments().stream()
                .flatMap(assignment -> DemoClockings.ofRecentDays(assignment.employeeId(), data.scheduleOf(assignment), DAYS_OF_RECENT_CLOCKINGS, now).stream())
                .forEach(registerClockEvent::register);
    }
}
