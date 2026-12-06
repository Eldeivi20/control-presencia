package software.ulpgc.presence.attendance;

import software.ulpgc.presence.attendance.control.AttendanceAction;
import software.ulpgc.presence.attendance.control.ClockCommand;
import software.ulpgc.presence.attendance.control.Command;
import software.ulpgc.presence.attendance.control.LoadEmployeesCommand;
import software.ulpgc.presence.attendance.control.RefreshCommand;
import software.ulpgc.presence.attendance.control.RegisterCorrectionCommand;
import software.ulpgc.presence.attendance.control.ReportingBackendProblems;
import software.ulpgc.presence.attendance.control.ShowPresenceCommand;
import software.ulpgc.presence.attendance.swing.AttendanceFrame;
import software.ulpgc.presence.attendance.swing.CorrectionDialog;
import software.ulpgc.presence.client.AttendanceGateway;
import software.ulpgc.presence.client.model.ClockEventType;

public final class AttendanceApplication {
    private AttendanceApplication() {
    }

    public static AttendanceFrame assembledOver(AttendanceGateway gateway) {
        AttendanceFrame frame = new AttendanceFrame();
        Command loadEmployees = new LoadEmployeesCommand(gateway, frame);
        Command showPresence = new ShowPresenceCommand(gateway, frame, frame);
        frame.put(AttendanceAction.REFRESH, reportingProblems(new RefreshCommand(frame, loadEmployees, showPresence), frame));
        frame.put(AttendanceAction.SHOW_PRESENCE, reportingProblems(showPresence, frame));
        frame.put(AttendanceAction.CLOCK_IN, reportingProblems(new ClockCommand(gateway, frame, frame, ClockEventType.CLOCK_IN), frame));
        frame.put(AttendanceAction.CLOCK_OUT, reportingProblems(new ClockCommand(gateway, frame, frame, ClockEventType.CLOCK_OUT), frame));
        frame.put(AttendanceAction.REGISTER_CORRECTION,
                reportingProblems(new RegisterCorrectionCommand(gateway, frame, new CorrectionDialog(frame), frame), frame));
        return frame;
    }

    private static Command reportingProblems(Command command, AttendanceFrame frame) {
        return new ReportingBackendProblems(command, frame);
    }
}
