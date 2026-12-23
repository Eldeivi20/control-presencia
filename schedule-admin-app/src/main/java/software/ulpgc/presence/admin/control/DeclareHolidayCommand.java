package software.ulpgc.presence.admin.control;

import software.ulpgc.presence.admin.view.AdministrationTexts;
import software.ulpgc.presence.admin.view.HolidayForm;
import software.ulpgc.presence.admin.view.HolidaysDisplay;
import software.ulpgc.presence.client.AdministrationGateway;
import software.ulpgc.presence.client.model.Holiday;
import software.ulpgc.presence.desktop.control.Command;
import software.ulpgc.presence.desktop.view.SuccessDisplay;

public class DeclareHolidayCommand implements Command {
    private final AdministrationGateway gateway;
    private final HolidayForm form;
    private final HolidaysDisplay holidaysDisplay;
    private final SuccessDisplay successDisplay;

    public DeclareHolidayCommand(AdministrationGateway gateway, HolidayForm form, HolidaysDisplay holidaysDisplay, SuccessDisplay successDisplay) {
        this.gateway = gateway;
        this.form = form;
        this.holidaysDisplay = holidaysDisplay;
        this.successDisplay = successDisplay;
    }

    @Override
    public void execute() {
        Holiday declared = gateway.declareHoliday(form.holidayToDeclare());
        holidaysDisplay.showHolidays(gateway.holidays());
        successDisplay.showSuccess(AdministrationTexts.declaredHolidayOf(declared));
    }
}
