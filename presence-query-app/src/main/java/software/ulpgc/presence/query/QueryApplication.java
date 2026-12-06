package software.ulpgc.presence.query;

import software.ulpgc.presence.client.QueryGateway;
import software.ulpgc.presence.desktop.control.Command;
import software.ulpgc.presence.desktop.control.LoadEmployeesCommand;
import software.ulpgc.presence.desktop.control.ReportingBackendProblems;
import software.ulpgc.presence.query.control.QueryAction;
import software.ulpgc.presence.query.control.ShowAttendanceReportCommand;
import software.ulpgc.presence.query.control.ShowAuditTrailCommand;
import software.ulpgc.presence.query.control.ShowClockEventsCommand;
import software.ulpgc.presence.query.control.ShowDailyOverviewCommand;
import software.ulpgc.presence.query.control.ShowIncidentsCommand;
import software.ulpgc.presence.query.swing.QueryFrame;

public final class QueryApplication {
    private QueryApplication() {
    }

    public static QueryFrame assembledOver(QueryGateway gateway) {
        QueryFrame frame = new QueryFrame();
        frame.put(QueryAction.LOAD_EMPLOYEES, reportingProblems(new LoadEmployeesCommand(gateway, frame), frame));
        frame.put(QueryAction.SHOW_DAILY_OVERVIEW,
                reportingProblems(new ShowDailyOverviewCommand(gateway, frame.overviewDaySelection(), frame), frame));
        frame.put(QueryAction.SHOW_ATTENDANCE_REPORT, reportingProblems(new ShowAttendanceReportCommand(
                gateway, frame.reportEmployeeSelection(), frame.reportPeriodSelection(), frame, frame), frame));
        frame.put(QueryAction.SHOW_CLOCK_EVENTS, reportingProblems(new ShowClockEventsCommand(
                gateway, frame.clockEventsEmployeeSelection(), frame.clockEventsPeriodSelection(), frame, frame), frame));
        frame.put(QueryAction.SHOW_INCIDENTS, reportingProblems(new ShowIncidentsCommand(
                gateway, frame.incidentsPeriodSelection(), frame.incidentTypeSelection(), frame), frame));
        frame.put(QueryAction.SHOW_AUDIT_TRAIL,
                reportingProblems(new ShowAuditTrailCommand(gateway, frame.auditPeriodSelection(), frame), frame));
        return frame;
    }

    private static Command reportingProblems(Command command, QueryFrame frame) {
        return new ReportingBackendProblems(command, frame);
    }
}
