package software.ulpgc.presence.application.fakes;

import software.ulpgc.presence.application.port.out.HolidayRepository;
import software.ulpgc.presence.domain.model.calendar.Holiday;

import java.util.ArrayList;
import java.util.List;

public class InMemoryHolidayRepository implements HolidayRepository {
    private final List<Holiday> holidays = new ArrayList<>();

    @Override
    public void save(Holiday holiday) {
        holidays.add(holiday);
    }

    @Override
    public List<Holiday> findAll() {
        return List.copyOf(holidays);
    }
}
