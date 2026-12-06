package software.ulpgc.presence.query.view;

import software.ulpgc.presence.client.model.EmployeeDailyAttendance;

import java.util.List;

public interface DailyOverviewDisplay {
    void showDailyOverview(List<EmployeeDailyAttendance> overview);
}
