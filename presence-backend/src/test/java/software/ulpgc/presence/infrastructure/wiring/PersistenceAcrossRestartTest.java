package software.ulpgc.presence.infrastructure.wiring;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import software.ulpgc.presence.application.audit.AuditAction;
import software.ulpgc.presence.application.audit.AuditEntry;
import software.ulpgc.presence.application.port.in.ClockEventRequest;
import software.ulpgc.presence.application.port.in.CurrentPresence;
import software.ulpgc.presence.domain.exceptions.DuplicateClockInException;
import software.ulpgc.presence.domain.model.attendance.ClockEventOrigin;
import software.ulpgc.presence.domain.model.attendance.ClockEventType;
import software.ulpgc.presence.domain.model.attendance.DailyStatus;
import software.ulpgc.presence.domain.model.attendance.PunctualityTolerance;
import software.ulpgc.presence.domain.model.employee.Employee;
import software.ulpgc.presence.domain.model.employee.EmployeeId;
import software.ulpgc.presence.domain.model.schedule.Schedule;
import software.ulpgc.presence.domain.model.schedule.ScheduleAssignment;
import software.ulpgc.presence.domain.model.schedule.ScheduleId;
import software.ulpgc.presence.domain.model.schedule.SplitSchedule;
import software.ulpgc.presence.domain.model.schedule.WorkingDays;
import software.ulpgc.presence.domain.model.time.DateRange;

import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static software.ulpgc.presence.domain.model.schedule.ExampleSchedules.hours;

class PersistenceAcrossRestartTest {
    private static final LocalDateTime MONDAY_AT_9_58 = LocalDateTime.of(2026, 11, 23, 9, 58);
    private static final LocalDateTime MONDAY_AT_NOON = LocalDateTime.of(2026, 11, 23, 12, 0);
    private static final Employee SHOP_ASSISTANT = new Employee(new EmployeeId("EMP-010"), "Shop assistant", "Shop");
    private static final Schedule SHOP = SplitSchedule.of(new ScheduleId("shop-split"), "Shop, Monday to Friday 10:00-14:00 and 17:00-20:00",
            WorkingDays.mondayToFriday(), List.of(hours(10, 14), hours(17, 20)));
    private static final ScheduleAssignment SHOP_DURING_NOVEMBER = new ScheduleAssignment(SHOP_ASSISTANT.id(), SHOP.id(),
            new DateRange(LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30)));

    @TempDir
    Path temporaryFolder;

    private PresenceUseCases backendStartedAt(LocalDateTime now) {
        return PresenceUseCases.wiredOverSqlite(temporaryFolder.resolve("data").resolve("presence.db"), () -> now, PunctualityTolerance.ofMinutes(5));
    }

    private static ClockEventRequest clockInNow() {
        return ClockEventRequest.atCurrentTime(SHOP_ASSISTANT.id(), ClockEventType.CLOCK_IN, ClockEventOrigin.ATTENDANCE_APP);
    }

    @BeforeEach
    void registerAShopAssistantWhoClocksInBeforeTheRestart() {
        PresenceUseCases firstRun = backendStartedAt(MONDAY_AT_9_58);
        firstRun.registerEmployee().register(SHOP_ASSISTANT);
        firstRun.defineSchedule().define(SHOP);
        firstRun.assignSchedule().assign(SHOP_DURING_NOVEMBER);
        firstRun.registerClockEvent().register(clockInNow());
    }

    @Test
    void employeeScheduleAndAssignmentAreStillThereAfterARestart() {
        PresenceUseCases afterRestart = backendStartedAt(MONDAY_AT_NOON);
        assertEquals(List.of(SHOP_ASSISTANT), afterRestart.listEmployees().listEmployees());
        assertEquals(List.of(SHOP), afterRestart.listSchedules().listSchedules());
        assertEquals(List.of(SHOP_DURING_NOVEMBER), afterRestart.listAssignments().assignmentsOf(SHOP_ASSISTANT.id()));
    }

    @Test
    void openClockInIsStillThereAfterARestart() {
        CurrentPresence presence = backendStartedAt(MONDAY_AT_NOON).getCurrentPresence().currentPresenceOf(SHOP_ASSISTANT.id());
        assertEquals(Optional.of(MONDAY_AT_9_58), presence.clockedInSince());
        assertEquals(DailyStatus.PRESENT, presence.currentWorkday().orElseThrow().status());
    }

    @Test
    void clockingInAgainAfterTheRestartIsStillADuplicate() {
        PresenceUseCases afterRestart = backendStartedAt(MONDAY_AT_NOON);
        assertThrows(DuplicateClockInException.class, () -> afterRestart.registerClockEvent().register(clockInNow()));
    }

    @Test
    void auditTrailIsStillThereAfterARestart() {
        List<AuditAction> actions = backendStartedAt(MONDAY_AT_NOON).queryAuditTrail()
                .entriesIn(DateRange.singleDay(MONDAY_AT_NOON.toLocalDate())).stream()
                .map(AuditEntry::action)
                .toList();
        assertEquals(List.of(
                AuditAction.EMPLOYEE_REGISTERED,
                AuditAction.SCHEDULE_DEFINED,
                AuditAction.SCHEDULE_ASSIGNED,
                AuditAction.CLOCK_EVENT_REGISTERED), actions);
    }
}
