package software.ulpgc.presence.infrastructure.persistence.sqlite;

import software.ulpgc.presence.application.port.out.ScheduleRepository;
import software.ulpgc.presence.domain.model.schedule.ContinuousSchedule;
import software.ulpgc.presence.domain.model.schedule.Guard;
import software.ulpgc.presence.domain.model.schedule.OnCallSchedule;
import software.ulpgc.presence.domain.model.schedule.RestDay;
import software.ulpgc.presence.domain.model.schedule.RotatingShiftSchedule;
import software.ulpgc.presence.domain.model.schedule.RotationDay;
import software.ulpgc.presence.domain.model.schedule.Schedule;
import software.ulpgc.presence.domain.model.schedule.ScheduleId;
import software.ulpgc.presence.domain.model.schedule.Shift;
import software.ulpgc.presence.domain.model.schedule.SplitSchedule;
import software.ulpgc.presence.domain.model.schedule.WeeklyTimetable;
import software.ulpgc.presence.domain.model.schedule.WorkingDays;
import software.ulpgc.presence.domain.model.time.TimeSlot;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static software.ulpgc.presence.domain.model.RequiredValues.requirePresent;

public class SqliteScheduleRepository implements ScheduleRepository {
    private static final String SELECT_SCHEDULES = "SELECT id, name, type, working_days, cycle_start FROM schedules";
    private static final String WORKING_DAYS_SEPARATOR = ",";

    private final SqliteDatabase database;

    public SqliteScheduleRepository(SqliteDatabase database) {
        this.database = requirePresent(database, "sqlite database");
    }

    @Override
    public void save(Schedule schedule) {
        database.write(session -> {
            deleteDetailsOf(session, schedule.id());
            switch (schedule) {
                case ContinuousSchedule continuous -> saveWeekly(session, continuous, StoredScheduleType.CONTINUOUS, continuous.timetable());
                case SplitSchedule split -> saveWeekly(session, split, StoredScheduleType.SPLIT, split.timetable());
                case RotatingShiftSchedule rotating -> saveRotating(session, rotating);
                case OnCallSchedule onCall -> saveOnCall(session, onCall);
            }
        });
    }

    @Override
    public Optional<Schedule> findById(ScheduleId scheduleId) {
        return database.read(session -> session.query(SELECT_SCHEDULES + " WHERE id = ?", StoredHeader::from, scheduleId.value())
                .stream()
                .findFirst()
                .map(header -> scheduleFrom(session, header)));
    }

    @Override
    public List<Schedule> findAll() {
        return database.read(session -> session.query(SELECT_SCHEDULES + " ORDER BY id", StoredHeader::from).stream()
                .map(header -> scheduleFrom(session, header))
                .toList());
    }

    private static void deleteDetailsOf(SqliteSession session, ScheduleId scheduleId) {
        List.of("schedule_daily_slots", "schedule_rotation_days", "schedule_guards")
                .forEach(table -> session.execute("DELETE FROM " + table + " WHERE schedule_id = ?", scheduleId.value()));
    }

    private static void saveHeader(SqliteSession session, Schedule schedule, StoredScheduleType type, String workingDays, String cycleStart) {
        session.execute("""
                        INSERT INTO schedules (id, name, type, working_days, cycle_start) VALUES (?, ?, ?, ?, ?)
                        ON CONFLICT (id) DO UPDATE SET name = excluded.name, type = excluded.type,
                            working_days = excluded.working_days, cycle_start = excluded.cycle_start""",
                schedule.id().value(), schedule.name(), type.name(), workingDays, cycleStart);
    }

    private static void saveWeekly(SqliteSession session, Schedule schedule, StoredScheduleType type, WeeklyTimetable timetable) {
        saveHeader(session, schedule, type, textOf(timetable.workingDays()), null);
        List<TimeSlot> slots = timetable.dailySlots();
        IntStream.range(0, slots.size()).forEach(position -> session.execute(
                "INSERT INTO schedule_daily_slots (schedule_id, position, start_time, length) VALUES (?, ?, ?, ?)",
                schedule.id().value(), position, slots.get(position).start().toString(), slots.get(position).length().toString()));
    }

    private static void saveRotating(SqliteSession session, RotatingShiftSchedule schedule) {
        saveHeader(session, schedule, StoredScheduleType.ROTATING_SHIFTS, null, schedule.cycleStart().toString());
        IntStream.range(0, schedule.cycleLength())
                .forEach(position -> saveRotationDay(session, schedule.id(), position, schedule.cycle().get(position)));
    }

    private static void saveRotationDay(SqliteSession session, ScheduleId scheduleId, int position, RotationDay day) {
        String insert = "INSERT INTO schedule_rotation_days (schedule_id, position, shift_name, start_time, length) VALUES (?, ?, ?, ?, ?)";
        switch (day) {
            case Shift shift -> session.execute(insert, scheduleId.value(), position,
                    shift.name(), shift.slot().start().toString(), shift.slot().length().toString());
            case RestDay _ -> session.execute(insert, scheduleId.value(), position, null, null, null);
        }
    }

    private static void saveOnCall(SqliteSession session, OnCallSchedule schedule) {
        saveHeader(session, schedule, StoredScheduleType.ON_CALL, null, null);
        schedule.guards().forEach(guard -> session.execute(
                "INSERT INTO schedule_guards (schedule_id, guard_date, start_time, length) VALUES (?, ?, ?, ?)",
                schedule.id().value(), guard.date().toString(), guard.slot().start().toString(), guard.slot().length().toString()));
    }

    private static Schedule scheduleFrom(SqliteSession session, StoredHeader header) {
        return switch (header.type()) {
            case CONTINUOUS -> new ContinuousSchedule(header.id(), header.name(), timetableOf(session, header));
            case SPLIT -> new SplitSchedule(header.id(), header.name(), timetableOf(session, header));
            case ROTATING_SHIFTS -> new RotatingShiftSchedule(header.id(), header.name(), LocalDate.parse(header.cycleStart()), rotationOf(session, header.id()));
            case ON_CALL -> new OnCallSchedule(header.id(), header.name(), guardsOf(session, header.id()));
        };
    }

    private static WeeklyTimetable timetableOf(SqliteSession session, StoredHeader header) {
        List<TimeSlot> slots = session.query(
                "SELECT start_time, length FROM schedule_daily_slots WHERE schedule_id = ? ORDER BY position",
                SqliteScheduleRepository::slotFrom, header.id().value());
        return new WeeklyTimetable(workingDaysFrom(header.workingDays()), slots);
    }

    private static List<RotationDay> rotationOf(SqliteSession session, ScheduleId scheduleId) {
        return session.query(
                "SELECT shift_name, start_time, length FROM schedule_rotation_days WHERE schedule_id = ? ORDER BY position",
                SqliteScheduleRepository::rotationDayFrom, scheduleId.value());
    }

    private static List<Guard> guardsOf(SqliteSession session, ScheduleId scheduleId) {
        return session.query(
                "SELECT guard_date, start_time, length FROM schedule_guards WHERE schedule_id = ? ORDER BY guard_date, start_time",
                row -> new Guard(LocalDate.parse(row.getString("guard_date")), slotFrom(row)), scheduleId.value());
    }

    private static RotationDay rotationDayFrom(ResultSet row) throws SQLException {
        String shiftName = row.getString("shift_name");
        if (shiftName == null) return new RestDay();
        return new Shift(shiftName, slotFrom(row));
    }

    private static TimeSlot slotFrom(ResultSet row) throws SQLException {
        return new TimeSlot(LocalTime.parse(row.getString("start_time")), Duration.parse(row.getString("length")));
    }

    private static String textOf(WorkingDays workingDays) {
        return workingDays.days().stream()
                .map(DayOfWeek::name)
                .collect(Collectors.joining(WORKING_DAYS_SEPARATOR));
    }

    private static WorkingDays workingDaysFrom(String text) {
        return new WorkingDays(Arrays.stream(text.split(WORKING_DAYS_SEPARATOR))
                .map(DayOfWeek::valueOf)
                .collect(Collectors.toSet()));
    }

    private record StoredHeader(ScheduleId id, String name, StoredScheduleType type, String workingDays, String cycleStart) {
        static StoredHeader from(ResultSet row) throws SQLException {
            return new StoredHeader(
                    new ScheduleId(row.getString("id")),
                    row.getString("name"),
                    StoredScheduleType.valueOf(row.getString("type")),
                    row.getString("working_days"),
                    row.getString("cycle_start"));
        }
    }
}
