package software.ulpgc.presence.application.service;

import software.ulpgc.presence.application.port.in.CurrentPresence;
import software.ulpgc.presence.application.port.in.GetCurrentPresenceUseCase;
import software.ulpgc.presence.application.port.out.TimeProvider;
import software.ulpgc.presence.domain.model.attendance.DailyAttendance;
import software.ulpgc.presence.domain.model.employee.EmployeeId;
import software.ulpgc.presence.domain.model.schedule.SchedulePlan;
import software.ulpgc.presence.domain.model.time.DateRange;
import software.ulpgc.presence.domain.service.PresenceEvaluator;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static software.ulpgc.presence.domain.model.RequiredValues.requirePresent;

public class GetCurrentPresenceService implements GetCurrentPresenceUseCase {
    private final PersonnelFiles personnelFiles;
    private final PresenceEvaluator evaluator;
    private final TimeProvider timeProvider;

    public GetCurrentPresenceService(PersonnelFiles personnelFiles, PresenceEvaluator evaluator, TimeProvider timeProvider) {
        this.personnelFiles = requirePresent(personnelFiles, "personnel files");
        this.evaluator = requirePresent(evaluator, "presence evaluator");
        this.timeProvider = requirePresent(timeProvider, "time provider");
    }

    @Override
    public CurrentPresence currentPresenceOf(EmployeeId employeeId) {
        PersonnelFile file = personnelFiles.of(employeeId);
        LocalDateTime now = timeProvider.now();
        LocalDate today = now.toLocalDate();
        List<DailyAttendance> yesterdayAndToday = file.attendanceIn(new DateRange(today.minusDays(1), today), evaluator, now);
        return new CurrentPresence(file.employee(), file.timeline().openClockIn(), currentWorkdayOf(yesterdayAndToday, file.plan()));
    }

    private static Optional<DailyAttendance> currentWorkdayOf(List<DailyAttendance> yesterdayAndToday, SchedulePlan plan) {
        Optional<DailyAttendance> workdayWithOpenClockIn = yesterdayAndToday.stream()
                .filter(day -> day.workday().isClockedIn())
                .findFirst();
        DailyAttendance today = yesterdayAndToday.getLast();
        return workdayWithOpenClockIn.or(() -> Optional.of(today).filter(day -> plan.covers(day.date())));
    }
}
