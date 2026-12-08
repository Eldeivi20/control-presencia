package software.ulpgc.presence.admin.control;

import software.ulpgc.presence.admin.view.AdministrationTexts;
import software.ulpgc.presence.admin.view.EmployeeForm;
import software.ulpgc.presence.client.AdministrationGateway;
import software.ulpgc.presence.client.model.Employee;
import software.ulpgc.presence.desktop.control.Command;
import software.ulpgc.presence.desktop.view.EmployeesDisplay;
import software.ulpgc.presence.desktop.view.SuccessDisplay;

public class RegisterEmployeeCommand implements Command {
    private final AdministrationGateway gateway;
    private final EmployeeForm form;
    private final EmployeesDisplay employeesDisplay;
    private final SuccessDisplay successDisplay;

    public RegisterEmployeeCommand(AdministrationGateway gateway, EmployeeForm form, EmployeesDisplay employeesDisplay,
                                   SuccessDisplay successDisplay) {
        this.gateway = gateway;
        this.form = form;
        this.employeesDisplay = employeesDisplay;
        this.successDisplay = successDisplay;
    }

    @Override
    public void execute() {
        Employee registered = gateway.registerEmployee(form.employeeToRegister());
        employeesDisplay.showEmployees(gateway.employees());
        successDisplay.showSuccess(AdministrationTexts.registeredEmployeeOf(registered));
    }
}
