package software.ulpgc.presence.admin.view;

import software.ulpgc.presence.client.model.Guard;
import software.ulpgc.presence.client.model.RotationDay;
import software.ulpgc.presence.client.model.Slot;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Arrays;
import java.util.List;
import java.util.function.Supplier;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

public final class ScheduleNotation {
    private static final String SLOT = "(\\d{1,2}:\\d{2})\\s*-\\s*(\\d{1,2}:\\d{2})";
    private static final Pattern SLOT_PATTERN = Pattern.compile(SLOT);
    private static final Pattern SHIFT_PATTERN = Pattern.compile("(.+?)\\s+" + SLOT);
    private static final Pattern GUARD_PATTERN = Pattern.compile("(\\d{1,2}/\\d{1,2}/\\d{4})\\s+" + SLOT);
    private static final String SLOT_SEPARATOR = ",";
    private static final String REST_DAY = "Descanso";
    private static final String END_OF_DAY = "24:00";
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("H:mm").withResolverStyle(ResolverStyle.STRICT);
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("d/M/uuuu").withResolverStyle(ResolverStyle.STRICT);
    private static final String UNREADABLE_SLOT =
            "No se entiende el tramo «%s». Escribe cada tramo como 08:00-15:00 y sepáralos con comas.";
    private static final String UNREADABLE_ROTATION_DAY =
            "No se entiende el día del ciclo «%s». Escribe un día por línea: un turno como «Mañana 07:00-15:00» o «Descanso».";
    private static final String UNREADABLE_GUARD =
            "No se entiende la guardia «%s». Escribe una guardia por línea, como «28/11/2026 08:00-08:00».";

    private ScheduleNotation() {
    }

    public static List<Slot> slotsIn(String text) {
        return Arrays.stream(text.split(SLOT_SEPARATOR))
                .map(String::strip)
                .filter(slot -> !slot.isEmpty())
                .map(ScheduleNotation::slotOf)
                .toList();
    }

    public static List<RotationDay> cycleIn(String text) {
        return linesOf(text).map(ScheduleNotation::rotationDayOf).toList();
    }

    public static List<Guard> guardsIn(String text) {
        return linesOf(text).map(ScheduleNotation::guardOf).toList();
    }

    private static Stream<String> linesOf(String text) {
        return text.lines().map(String::strip).filter(line -> !line.isEmpty());
    }

    private static Slot slotOf(String text) {
        return read(text, UNREADABLE_SLOT, () -> {
            Matcher slot = matched(SLOT_PATTERN, text);
            return new Slot(timeOf(slot.group(1)), timeOf(slot.group(2)));
        });
    }

    private static RotationDay rotationDayOf(String line) {
        if (line.equalsIgnoreCase(REST_DAY)) return RotationDay.restDay();
        return read(line, UNREADABLE_ROTATION_DAY, () -> {
            Matcher shift = matched(SHIFT_PATTERN, line);
            return RotationDay.shift(shift.group(1).strip(), timeOf(shift.group(2)), timeOf(shift.group(3)));
        });
    }

    private static Guard guardOf(String line) {
        return read(line, UNREADABLE_GUARD, () -> {
            Matcher guard = matched(GUARD_PATTERN, line);
            return new Guard(LocalDate.parse(guard.group(1), DATE), timeOf(guard.group(2)), timeOf(guard.group(3)));
        });
    }

    private static <T> T read(String text, String explanation, Supplier<T> reading) {
        try {
            return reading.get();
        } catch (IllegalArgumentException | DateTimeParseException exception) {
            throw new UnreadableScheduleException(explanation.formatted(text));
        }
    }

    private static Matcher matched(Pattern pattern, String text) {
        Matcher matcher = pattern.matcher(text);
        if (!matcher.matches()) throw new IllegalArgumentException(text);
        return matcher;
    }

    private static LocalTime timeOf(String text) {
        return text.equals(END_OF_DAY) ? LocalTime.MIDNIGHT : LocalTime.parse(text, TIME);
    }
}
