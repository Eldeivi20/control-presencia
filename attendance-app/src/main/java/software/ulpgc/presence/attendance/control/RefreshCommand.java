package software.ulpgc.presence.attendance.control;

import software.ulpgc.presence.desktop.control.Command;
import software.ulpgc.presence.desktop.view.EmployeeSelection;

public class RefreshCommand implements Command {
    private final EmployeeSelection selection;
    private final Command loadEmployees;
    private final Command showPresence;

    public RefreshCommand(EmployeeSelection selection, Command loadEmployees, Command showPresence) {
        this.selection = selection;
        this.loadEmployees = loadEmployees;
        this.showPresence = showPresence;
    }

    @Override
    public void execute() {
        if (selection.selectedEmployeeId().isEmpty()) loadEmployees.execute();
        else showPresence.execute();
    }
}
