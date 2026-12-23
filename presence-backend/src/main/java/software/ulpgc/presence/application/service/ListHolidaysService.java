package software.ulpgc.presence.application.service;

import software.ulpgc.presence.application.port.in.ListHolidaysUseCase;
import software.ulpgc.presence.domain.model.calendar.Holiday;

import java.util.List;

import static software.ulpgc.presence.domain.model.RequiredValues.requirePresent;

public class ListHolidaysService implements ListHolidaysUseCase {
    private final PersonnelFiles personnelFiles;

    public ListHolidaysService(PersonnelFiles personnelFiles) {
        this.personnelFiles = requirePresent(personnelFiles, "personnel files");
    }

    @Override
    public List<Holiday> listHolidays() {
        return personnelFiles.holidayCalendar().holidays();
    }
}
