package software.ulpgc.presence.application.port.in;

import software.ulpgc.presence.domain.model.calendar.Holiday;

import java.util.List;

public interface ListHolidaysUseCase {
    List<Holiday> listHolidays();
}
