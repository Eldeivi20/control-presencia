package software.ulpgc.presence.application.service;

import software.ulpgc.presence.application.port.in.DeclareHolidayUseCase;
import software.ulpgc.presence.application.port.out.HolidayRepository;
import software.ulpgc.presence.domain.model.calendar.Holiday;

import static software.ulpgc.presence.domain.model.RequiredValues.requirePresent;

public class DeclareHolidayService implements DeclareHolidayUseCase {
    private final PersonnelFiles personnelFiles;
    private final HolidayRepository holidays;

    public DeclareHolidayService(PersonnelFiles personnelFiles, HolidayRepository holidays) {
        this.personnelFiles = requirePresent(personnelFiles, "personnel files");
        this.holidays = requirePresent(holidays, "holiday repository");
    }

    @Override
    public Holiday declare(Holiday holiday) {
        requirePresent(holiday, "holiday to declare");
        holiday.workCenter().ifPresent(personnelFiles::requireWorkCenter);
        personnelFiles.holidayCalendar().declare(holiday);
        holidays.save(holiday);
        return holiday;
    }
}
