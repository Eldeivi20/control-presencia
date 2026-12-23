package software.ulpgc.presence.infrastructure.http.json;

import software.ulpgc.presence.domain.model.calendar.Holiday;
import software.ulpgc.presence.infrastructure.http.HttpValues;

import java.util.Optional;

public record HolidayJson(String date, String name, String workCenter) {
    public static HolidayJson from(Holiday holiday) {
        return new HolidayJson(holiday.date().toString(), holiday.name(), holiday.workCenter().orElse(null));
    }

    public Holiday toHoliday() {
        return new Holiday(HttpValues.date(date, "date"), name, Optional.ofNullable(workCenter));
    }
}
