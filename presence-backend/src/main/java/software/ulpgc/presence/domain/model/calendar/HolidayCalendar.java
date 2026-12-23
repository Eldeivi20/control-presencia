package software.ulpgc.presence.domain.model.calendar;

import software.ulpgc.presence.domain.exceptions.HolidayAlreadyDeclaredException;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import static software.ulpgc.presence.domain.model.RequiredValues.requirePresent;

public record HolidayCalendar(List<Holiday> holidays) {
    public HolidayCalendar {
        requireOneHolidayPerDayAndWorkCenter(requirePresent(holidays, "holidays"));
        holidays = inOrderOfDate(holidays);
    }

    public static HolidayCalendar empty() {
        return new HolidayCalendar(List.of());
    }

    public HolidayCalendar declare(Holiday holiday) {
        requirePresent(holiday, "declared holiday");
        return new HolidayCalendar(Stream.concat(holidays.stream(), Stream.of(holiday)).toList());
    }

    public Optional<Holiday> holidayOn(LocalDate date, String workCenter) {
        return holidays.stream()
                .filter(holiday -> holiday.date().equals(date) && holiday.appliesTo(workCenter))
                .findFirst();
    }

    private static List<Holiday> inOrderOfDate(List<Holiday> holidays) {
        return holidays.stream()
                .sorted(Comparator.comparing(Holiday::date))
                .toList();
    }

    private static void requireOneHolidayPerDayAndWorkCenter(List<Holiday> holidays) {
        Optional<Holiday> coincidingHoliday = IntStream.range(0, holidays.size())
                .filter(index -> holidays.subList(0, index).stream().anyMatch(holidays.get(index)::coincidesWith))
                .mapToObj(holidays::get)
                .findFirst();
        if (coincidingHoliday.isPresent()) throw new HolidayAlreadyDeclaredException(coincidingHoliday.get());
    }
}
