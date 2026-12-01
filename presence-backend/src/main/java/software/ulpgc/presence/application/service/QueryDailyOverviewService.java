package software.ulpgc.presence.application.service;

import software.ulpgc.presence.application.port.in.EmployeeDailyAttendance;
import software.ulpgc.presence.application.port.in.QueryDailyOverviewUseCase;
import software.ulpgc.presence.application.port.out.TimeProvider;
import software.ulpgc.presence.domain.model.time.DateRange;
import software.ulpgc.presence.domain.service.PresenceEvaluator;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

import static software.ulpgc.presence.domain.model.RequiredValues.requirePresent;

public class QueryDailyOverviewService implements QueryDailyOverviewUseCase {
    private final PersonnelFiles personnelFiles;
    private final PresenceEvaluator evaluator;
    private final TimeProvider timeProvider;

    public QueryDailyOverviewService(PersonnelFiles personnelFiles, PresenceEvaluator evaluator, TimeProvider timeProvider) {
        this.personnelFiles = requirePresent(personnelFiles, "personnel files");
        this.evaluator = requirePresent(evaluator, "presence evaluator");
        this.timeProvider = requirePresent(timeProvider, "time provider");
    }

    @Override
    public List<EmployeeDailyAttendance> overviewOn(LocalDate date) {
        DateRange singleDay = DateRange.singleDay(requirePresent(date, "overview date"));
        LocalDateTime now = timeProvider.now();
        return personnelFiles.all().stream()
                .map(file -> new EmployeeDailyAttendance(
                        file.employee(),
                        file.scheduledAttendanceIn(singleDay, evaluator, now).stream().findFirst()))
                .sorted(Comparator.comparing(entry -> entry.employee().id().value()))
                .toList();
    }
}
