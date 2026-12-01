package software.ulpgc.presence.application.service;

import software.ulpgc.presence.application.port.in.AttendanceReport;
import software.ulpgc.presence.application.port.in.QueryAttendanceUseCase;
import software.ulpgc.presence.application.port.out.TimeProvider;
import software.ulpgc.presence.domain.model.employee.EmployeeId;
import software.ulpgc.presence.domain.model.time.DateRange;
import software.ulpgc.presence.domain.service.PresenceEvaluator;

import static software.ulpgc.presence.domain.model.RequiredValues.requirePresent;

public class QueryAttendanceService implements QueryAttendanceUseCase {
    private final PersonnelFiles personnelFiles;
    private final PresenceEvaluator evaluator;
    private final TimeProvider timeProvider;

    public QueryAttendanceService(PersonnelFiles personnelFiles, PresenceEvaluator evaluator, TimeProvider timeProvider) {
        this.personnelFiles = requirePresent(personnelFiles, "personnel files");
        this.evaluator = requirePresent(evaluator, "presence evaluator");
        this.timeProvider = requirePresent(timeProvider, "time provider");
    }

    @Override
    public AttendanceReport attendanceOf(EmployeeId employeeId, DateRange period) {
        requirePresent(period, "queried period");
        PersonnelFile file = personnelFiles.of(employeeId);
        file.plan().requireCoverageOf(period);
        return new AttendanceReport(file.employee(), period, file.attendanceIn(period, evaluator, timeProvider.now()));
    }
}
