package software.ulpgc.presence.client;

import software.ulpgc.presence.client.model.Assignment;
import software.ulpgc.presence.client.model.Employee;
import software.ulpgc.presence.client.model.Holiday;
import software.ulpgc.presence.client.model.Justification;
import software.ulpgc.presence.client.model.Schedule;

import java.time.LocalDate;
import java.util.List;

public interface AdministrationGateway extends PresenceGateway {
    Employee registerEmployee(Employee employee);

    List<Schedule> schedules();

    Schedule defineSchedule(Schedule schedule);

    List<Assignment> assignmentsOf(String employeeId);

    Assignment assignSchedule(String employeeId, String scheduleId, LocalDate from, LocalDate to);

    List<Holiday> holidays();

    Holiday declareHoliday(Holiday holiday);

    List<Justification> justificationsOf(String employeeId);

    Justification justifyIncidents(Justification justification);
}
