package software.ulpgc.presence.infrastructure.http;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.function.Function;

import static software.ulpgc.presence.domain.model.RequiredValues.requirePresent;
import static software.ulpgc.presence.domain.model.RequiredValues.requireText;

public final class HttpValues {
    private HttpValues() {
    }

    public static <T> T required(T value, String field) {
        return requirePresent(value, field);
    }

    public static LocalDate date(String text, String field) {
        return parsed(text, field, LocalDate::parse, "a date like 2026-11-23");
    }

    public static LocalTime time(String text, String field) {
        return parsed(text, field, LocalTime::parse, "a time like 08:00");
    }

    public static LocalDateTime dateTime(String text, String field) {
        return parsed(text, field, LocalDateTime::parse, "a date and time like 2026-11-23T08:00:00");
    }

    public static <E extends Enum<E>> E enumValue(Class<E> type, String text, String field) {
        return parsed(text, field, value -> Enum.valueOf(type, value), "one of " + Arrays.toString(type.getEnumConstants()));
    }

    public static String text(LocalDateTime dateTime) {
        return DateTimeFormatter.ISO_LOCAL_DATE_TIME.format(dateTime);
    }

    public static long minutesOf(Duration duration) {
        return duration.toMinutes();
    }

    private static <T> T parsed(String text, String field, Function<String, T> parser, String expected) {
        String present = requireText(text, field);
        try {
            return parser.apply(present);
        } catch (RuntimeException exception) {
            throw new InvalidRequestException("Invalid value '" + present + "' for " + field + ", expected " + expected);
        }
    }
}
