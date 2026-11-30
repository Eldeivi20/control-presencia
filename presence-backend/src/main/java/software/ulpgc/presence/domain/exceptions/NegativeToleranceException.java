package software.ulpgc.presence.domain.exceptions;

import java.time.Duration;

public class NegativeToleranceException extends DomainException {
    public NegativeToleranceException(String toleranceName, Duration tolerance) {
        super(toleranceName + " cannot be negative, but was " + tolerance);
    }
}
