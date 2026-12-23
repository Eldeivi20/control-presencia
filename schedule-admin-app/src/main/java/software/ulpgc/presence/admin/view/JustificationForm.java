package software.ulpgc.presence.admin.view;

import software.ulpgc.presence.client.model.IncidentType;
import software.ulpgc.presence.desktop.view.EmployeeSelection;
import software.ulpgc.presence.desktop.view.PeriodSelection;

import java.util.Optional;

public interface JustificationForm extends EmployeeSelection, PeriodSelection {
    Optional<IncidentType> selectedIncidentType();

    String reason();
}
