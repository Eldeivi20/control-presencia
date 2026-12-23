package software.ulpgc.presence.application.port.out;

import software.ulpgc.presence.domain.model.calendar.Holiday;

import java.util.List;

public interface HolidayRepository {
    void save(Holiday holiday);

    List<Holiday> findAll();
}
