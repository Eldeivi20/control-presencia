package software.ulpgc.presence.admin;

import software.ulpgc.presence.admin.control.AdministrationAction;
import software.ulpgc.presence.admin.control.AssignScheduleCommand;
import software.ulpgc.presence.admin.control.DeclareHolidayCommand;
import software.ulpgc.presence.admin.control.DefineScheduleCommand;
import software.ulpgc.presence.admin.control.JustifyIncidentsCommand;
import software.ulpgc.presence.admin.control.LoadHolidaysCommand;
import software.ulpgc.presence.admin.control.LoadSchedulesCommand;
import software.ulpgc.presence.admin.control.RegisterEmployeeCommand;
import software.ulpgc.presence.admin.control.ShowAssignmentsCommand;
import software.ulpgc.presence.admin.control.ShowJustificationsCommand;
import software.ulpgc.presence.admin.swing.AdministrationFrame;
import software.ulpgc.presence.client.AdministrationGateway;
import software.ulpgc.presence.desktop.control.Command;
import software.ulpgc.presence.desktop.control.LoadEmployeesCommand;
import software.ulpgc.presence.desktop.control.ReportingBackendProblems;

public final class AdministrationApplication {
    private AdministrationApplication() {
    }

    public static AdministrationFrame assembledOver(AdministrationGateway gateway) {
        AdministrationFrame frame = new AdministrationFrame();
        frame.put(AdministrationAction.LOAD_SCHEDULES, reportingProblems(new LoadSchedulesCommand(gateway, frame), frame));
        frame.put(AdministrationAction.DEFINE_SCHEDULE,
                reportingProblems(new DefineScheduleCommand(gateway, frame.scheduleForm(), frame, frame, frame), frame));
        frame.put(AdministrationAction.SHOW_ASSIGNMENTS,
                reportingProblems(new ShowAssignmentsCommand(gateway, frame.assignmentForm(), frame), frame));
        frame.put(AdministrationAction.ASSIGN_SCHEDULE,
                reportingProblems(new AssignScheduleCommand(gateway, frame.assignmentForm(), frame, frame, frame), frame));
        frame.put(AdministrationAction.LOAD_EMPLOYEES, reportingProblems(new LoadEmployeesCommand(gateway, frame), frame));
        frame.put(AdministrationAction.REGISTER_EMPLOYEE,
                reportingProblems(new RegisterEmployeeCommand(gateway, frame.employeeForm(), frame, frame), frame));
        frame.put(AdministrationAction.LOAD_HOLIDAYS, reportingProblems(new LoadHolidaysCommand(gateway, frame), frame));
        frame.put(AdministrationAction.DECLARE_HOLIDAY,
                reportingProblems(new DeclareHolidayCommand(gateway, frame.holidayForm(), frame, frame), frame));
        frame.put(AdministrationAction.SHOW_JUSTIFICATIONS,
                reportingProblems(new ShowJustificationsCommand(gateway, frame.justificationForm(), frame), frame));
        frame.put(AdministrationAction.JUSTIFY_INCIDENTS,
                reportingProblems(new JustifyIncidentsCommand(gateway, frame.justificationForm(), frame, frame, frame), frame));
        return frame;
    }

    private static Command reportingProblems(Command command, AdministrationFrame frame) {
        return new ReportingBackendProblems(command, frame);
    }
}
