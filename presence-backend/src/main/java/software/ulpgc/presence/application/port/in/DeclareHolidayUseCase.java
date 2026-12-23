package software.ulpgc.presence.application.port.in;

import software.ulpgc.presence.domain.model.calendar.Holiday;

public interface DeclareHolidayUseCase {
    Holiday declare(Holiday holiday);
}
