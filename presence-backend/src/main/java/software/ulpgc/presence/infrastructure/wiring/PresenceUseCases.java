package software.ulpgc.presence.infrastructure.wiring;

import software.ulpgc.presence.application.audit.AuditedClockEventRegistration;
import software.ulpgc.presence.application.audit.AuditedEmployeeRegistration;
import software.ulpgc.presence.application.audit.AuditedHolidayDeclaration;
import software.ulpgc.presence.application.audit.AuditedIncidentJustification;
import software.ulpgc.presence.application.audit.AuditedScheduleAssignment;
import software.ulpgc.presence.application.audit.AuditedScheduleDefinition;
import software.ulpgc.presence.application.port.in.AssignScheduleUseCase;
import software.ulpgc.presence.application.port.in.DeclareHolidayUseCase;
import software.ulpgc.presence.application.port.in.DefineScheduleUseCase;
import software.ulpgc.presence.application.port.in.GetCurrentPresenceUseCase;
import software.ulpgc.presence.application.port.in.JustifyIncidentsUseCase;
import software.ulpgc.presence.application.port.in.ListAssignmentsUseCase;
import software.ulpgc.presence.application.port.in.ListEmployeesUseCase;
import software.ulpgc.presence.application.port.in.ListHolidaysUseCase;
import software.ulpgc.presence.application.port.in.ListJustificationsUseCase;
import software.ulpgc.presence.application.port.in.ListSchedulesUseCase;
import software.ulpgc.presence.application.port.in.QueryAttendanceUseCase;
import software.ulpgc.presence.application.port.in.QueryAuditTrailUseCase;
import software.ulpgc.presence.application.port.in.QueryClockEventsUseCase;
import software.ulpgc.presence.application.port.in.QueryDailyOverviewUseCase;
import software.ulpgc.presence.application.port.in.QueryIncidentsUseCase;
import software.ulpgc.presence.application.port.in.RegisterClockEventUseCase;
import software.ulpgc.presence.application.port.in.RegisterEmployeeUseCase;
import software.ulpgc.presence.application.port.out.TimeProvider;
import software.ulpgc.presence.application.service.AssignScheduleService;
import software.ulpgc.presence.application.service.DeclareHolidayService;
import software.ulpgc.presence.application.service.DefineScheduleService;
import software.ulpgc.presence.application.service.GetCurrentPresenceService;
import software.ulpgc.presence.application.service.JustifyIncidentsService;
import software.ulpgc.presence.application.service.ListAssignmentsService;
import software.ulpgc.presence.application.service.ListEmployeesService;
import software.ulpgc.presence.application.service.ListHolidaysService;
import software.ulpgc.presence.application.service.ListJustificationsService;
import software.ulpgc.presence.application.service.ListSchedulesService;
import software.ulpgc.presence.application.service.PersonnelFiles;
import software.ulpgc.presence.application.service.QueryAttendanceService;
import software.ulpgc.presence.application.service.QueryAuditTrailService;
import software.ulpgc.presence.application.service.QueryClockEventsService;
import software.ulpgc.presence.application.service.QueryDailyOverviewService;
import software.ulpgc.presence.application.service.QueryIncidentsService;
import software.ulpgc.presence.application.service.RegisterClockEventService;
import software.ulpgc.presence.application.service.RegisterEmployeeService;
import software.ulpgc.presence.domain.model.attendance.PunctualityTolerance;
import software.ulpgc.presence.domain.service.PresenceEvaluator;
import software.ulpgc.presence.infrastructure.persistence.sqlite.SqliteAssignmentRepository;
import software.ulpgc.presence.infrastructure.persistence.sqlite.SqliteAuditTrail;
import software.ulpgc.presence.infrastructure.persistence.sqlite.SqliteClockEventStore;
import software.ulpgc.presence.infrastructure.persistence.sqlite.SqliteDatabase;
import software.ulpgc.presence.infrastructure.persistence.sqlite.SqliteEmployeeRepository;
import software.ulpgc.presence.infrastructure.persistence.sqlite.SqliteHolidayRepository;
import software.ulpgc.presence.infrastructure.persistence.sqlite.SqliteJustificationRepository;
import software.ulpgc.presence.infrastructure.persistence.sqlite.SqliteScheduleRepository;
import software.ulpgc.presence.infrastructure.seed.InitialDataLoader;

import java.nio.file.Path;

public record PresenceUseCases(
        RegisterEmployeeUseCase registerEmployee,
        ListEmployeesUseCase listEmployees,
        DefineScheduleUseCase defineSchedule,
        ListSchedulesUseCase listSchedules,
        AssignScheduleUseCase assignSchedule,
        ListAssignmentsUseCase listAssignments,
        DeclareHolidayUseCase declareHoliday,
        ListHolidaysUseCase listHolidays,
        JustifyIncidentsUseCase justifyIncidents,
        ListJustificationsUseCase listJustifications,
        RegisterClockEventUseCase registerClockEvent,
        GetCurrentPresenceUseCase getCurrentPresence,
        QueryAttendanceUseCase queryAttendance,
        QueryClockEventsUseCase queryClockEvents,
        QueryIncidentsUseCase queryIncidents,
        QueryDailyOverviewUseCase queryDailyOverview,
        QueryAuditTrailUseCase queryAuditTrail,
        InitialDataLoader initialDataLoader) {

    public static PresenceUseCases wiredOverSqlite(Path databaseFile, TimeProvider timeProvider, PunctualityTolerance tolerance) {
        SqliteDatabase database = SqliteDatabase.openWithSchema(databaseFile);
        SqliteEmployeeRepository employees = new SqliteEmployeeRepository(database);
        SqliteScheduleRepository schedules = new SqliteScheduleRepository(database);
        SqliteAssignmentRepository assignments = new SqliteAssignmentRepository(database);
        SqliteClockEventStore clockEvents = new SqliteClockEventStore(database);
        SqliteHolidayRepository holidays = new SqliteHolidayRepository(database);
        SqliteJustificationRepository justifications = new SqliteJustificationRepository(database);
        SqliteAuditTrail auditTrail = new SqliteAuditTrail(database);
        PersonnelFiles personnelFiles = new PersonnelFiles(employees, schedules, assignments, clockEvents, holidays, justifications);
        PresenceEvaluator evaluator = new PresenceEvaluator(tolerance);

        RegisterEmployeeUseCase registerEmployee = new AuditedEmployeeRegistration(new RegisterEmployeeService(employees), auditTrail, timeProvider);
        ListEmployeesUseCase listEmployees = new ListEmployeesService(employees);
        DefineScheduleUseCase defineSchedule = new AuditedScheduleDefinition(new DefineScheduleService(schedules), auditTrail, timeProvider);
        AssignScheduleUseCase assignSchedule = new AuditedScheduleAssignment(new AssignScheduleService(personnelFiles, assignments), auditTrail, timeProvider);
        DeclareHolidayUseCase declareHoliday = new AuditedHolidayDeclaration(new DeclareHolidayService(personnelFiles, holidays), auditTrail, timeProvider);
        JustifyIncidentsUseCase justifyIncidents = new AuditedIncidentJustification(
                new JustifyIncidentsService(personnelFiles, justifications), auditTrail, timeProvider);
        RegisterClockEventUseCase registerClockEvent = new AuditedClockEventRegistration(
                new RegisterClockEventService(personnelFiles, clockEvents, timeProvider), auditTrail, timeProvider);

        return new PresenceUseCases(
                registerEmployee,
                listEmployees,
                defineSchedule,
                new ListSchedulesService(schedules),
                assignSchedule,
                new ListAssignmentsService(personnelFiles),
                declareHoliday,
                new ListHolidaysService(personnelFiles),
                justifyIncidents,
                new ListJustificationsService(personnelFiles),
                registerClockEvent,
                new GetCurrentPresenceService(personnelFiles, evaluator, timeProvider),
                new QueryAttendanceService(personnelFiles, evaluator, timeProvider),
                new QueryClockEventsService(personnelFiles),
                new QueryIncidentsService(personnelFiles, evaluator, timeProvider),
                new QueryDailyOverviewService(personnelFiles, evaluator, timeProvider),
                new QueryAuditTrailService(auditTrail),
                new InitialDataLoader(listEmployees, registerEmployee, defineSchedule, assignSchedule, declareHoliday, registerClockEvent,
                        justifyIncidents, timeProvider));
    }
}
