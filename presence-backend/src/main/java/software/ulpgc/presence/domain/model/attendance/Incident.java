package software.ulpgc.presence.domain.model.attendance;

import software.ulpgc.presence.domain.exceptions.NegativeDeviationException;
import software.ulpgc.presence.domain.model.employee.EmployeeId;

import java.time.Duration;
import java.time.LocalDate;
import java.util.Optional;

import static software.ulpgc.presence.domain.model.RequiredValues.requirePresent;
import static software.ulpgc.presence.domain.model.RequiredValues.requireText;

public record Incident(EmployeeId employeeId, LocalDate date, IncidentType type, Duration deviation, Optional<String> justification) {
    public Incident {
        employeeId = requirePresent(employeeId, "incident employee id");
        date = requirePresent(date, "incident date");
        type = requirePresent(type, "incident type");
        deviation = requirePresent(deviation, "incident deviation");
        if (deviation.isNegative()) throw new NegativeDeviationException(deviation);
        justification = requirePresent(justification, "incident justification").map(reason -> requireText(reason, "incident justification"));
    }

    public Incident(EmployeeId employeeId, LocalDate date, IncidentType type, Duration deviation) {
        this(employeeId, date, type, deviation, Optional.empty());
    }

    public static Incident withoutDeviation(EmployeeId employeeId, LocalDate date, IncidentType type) {
        return new Incident(employeeId, date, type, Duration.ZERO);
    }

    public Incident justifiedBecause(String reason) {
        return new Incident(employeeId, date, type, deviation, Optional.of(requireText(reason, "incident justification")));
    }

    public boolean isJustified() {
        return justification.isPresent();
    }
}
