package software.ulpgc.presence.admin.control;

import software.ulpgc.presence.admin.view.JustificationsDisplay;
import software.ulpgc.presence.client.AdministrationGateway;
import software.ulpgc.presence.desktop.control.Command;
import software.ulpgc.presence.desktop.view.EmployeeSelection;

public class ShowJustificationsCommand implements Command {
    private final AdministrationGateway gateway;
    private final EmployeeSelection selection;
    private final JustificationsDisplay display;

    public ShowJustificationsCommand(AdministrationGateway gateway, EmployeeSelection selection, JustificationsDisplay display) {
        this.gateway = gateway;
        this.selection = selection;
        this.display = display;
    }

    @Override
    public void execute() {
        selection.selectedEmployeeId().ifPresent(this::showJustificationsOf);
    }

    private void showJustificationsOf(String employeeId) {
        display.showJustifications(gateway.justificationsOf(employeeId));
    }
}
