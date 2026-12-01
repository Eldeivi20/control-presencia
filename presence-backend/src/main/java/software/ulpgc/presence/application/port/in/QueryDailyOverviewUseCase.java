package software.ulpgc.presence.application.port.in;

import java.time.LocalDate;
import java.util.List;

public interface QueryDailyOverviewUseCase {
    List<EmployeeDailyAttendance> overviewOn(LocalDate date);
}
