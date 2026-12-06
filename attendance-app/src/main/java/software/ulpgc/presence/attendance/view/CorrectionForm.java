package software.ulpgc.presence.attendance.view;

import java.util.Optional;

public interface CorrectionForm {
    Optional<Correction> askForCorrection();
}
