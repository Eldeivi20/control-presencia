package software.ulpgc.presence.admin.view;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.client.model.RotationDay;
import software.ulpgc.presence.client.model.Schedule;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static java.time.DayOfWeek.FRIDAY;
import static java.time.DayOfWeek.MONDAY;
import static java.time.DayOfWeek.SATURDAY;
import static java.time.DayOfWeek.SUNDAY;
import static java.time.DayOfWeek.WEDNESDAY;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static software.ulpgc.presence.admin.view.SampleSchedules.EMERGENCY_GUARDS;
import static software.ulpgc.presence.admin.view.SampleSchedules.HOSPITAL_WARD;
import static software.ulpgc.presence.admin.view.SampleSchedules.OFFICE;
import static software.ulpgc.presence.admin.view.SampleSchedules.RESTAURANT;
import static software.ulpgc.presence.admin.view.SampleSchedules.guard;
import static software.ulpgc.presence.admin.view.SampleSchedules.officeWorking;

class ScheduleDetailsTest {
    @Test
    void weeklySchedulesTellTheirRangeOfDaysAndEverySlot() {
        assertEquals("De lunes a viernes, de 08:00 a 15:00", ScheduleDetails.of(OFFICE));
        assertEquals("De martes a domingo, de 12:00 a 16:00 y de 20:00 a 00:00", ScheduleDetails.of(RESTAURANT));
    }

    @Test
    void scatteredOrFewWorkingDaysAreListedOneByOne() {
        assertEquals("Lunes, miércoles y viernes, de 08:00 a 15:00", ScheduleDetails.of(officeWorking(List.of(FRIDAY, MONDAY, WEDNESDAY))));
        assertEquals("Sábado y domingo, de 08:00 a 15:00", ScheduleDetails.of(officeWorking(List.of(SATURDAY, SUNDAY))));
        assertEquals("Miércoles, de 08:00 a 15:00", ScheduleDetails.of(officeWorking(List.of(WEDNESDAY))));
    }

    @Test
    void wholeWeekIsWrittenAsEveryDay() {
        assertEquals("Todos los días, de 08:00 a 15:00", ScheduleDetails.of(officeWorking(List.of(DayOfWeek.values()))));
    }

    @Test
    void shiftCyclesGroupTheDaysThatRepeatInARow() {
        assertEquals("Ciclo de 8 días desde el 02/11/2026: 2 de Mañana (07:00 a 15:00), 2 de Tarde (15:00 a 23:00), "
                + "2 de Noche (23:00 a 07:00) y 2 de descanso", ScheduleDetails.of(HOSPITAL_WARD));
    }

    @Test
    void daysThatDoNotRepeatInARowAreNotCounted() {
        Schedule lab = Schedule.rotatingShifts("lab-shifts", "Laboratorio", LocalDate.of(2026, 12, 7), List.of(
                RotationDay.shift("Mañana", LocalTime.of(7, 0), LocalTime.of(15, 0)), RotationDay.restDay(),
                RotationDay.shift("Mañana", LocalTime.of(7, 0), LocalTime.of(15, 0))));
        assertEquals("Ciclo de 3 días desde el 07/12/2026: Mañana (07:00 a 15:00), descanso y Mañana (07:00 a 15:00)", ScheduleDetails.of(lab));
    }

    @Test
    void guardsAreCountedFromTheFirstToTheLast() {
        assertEquals("3 guardias del 25/11/2026 al 02/12/2026", ScheduleDetails.of(EMERGENCY_GUARDS));
        Schedule singleGuard = Schedule.onCall("single-guard", "Guardia suelta", List.of(guard(LocalDate.of(2026, 11, 28), 8, 8)));
        assertEquals("1 guardia el 28/11/2026", ScheduleDetails.of(singleGuard));
    }
}
