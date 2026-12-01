package software.ulpgc.presence.infrastructure.persistence.sqlite;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import software.ulpgc.presence.application.audit.AuditAction;
import software.ulpgc.presence.application.audit.AuditEntry;
import software.ulpgc.presence.domain.model.time.DateRange;

import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SqliteAuditTrailTest {
    private static final AuditEntry FIRST_OF_NOVEMBER = entryAt(LocalDateTime.of(2026, 11, 1, 0, 0));
    private static final AuditEntry LAST_MINUTE_OF_NOVEMBER = entryAt(LocalDateTime.of(2026, 11, 30, 23, 59, 59));
    private static final AuditEntry FIRST_OF_DECEMBER = entryAt(LocalDateTime.of(2026, 12, 1, 0, 0));
    private static final DateRange NOVEMBER = new DateRange(LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30));

    @TempDir
    Path temporaryFolder;

    private SqliteAuditTrail auditTrail;

    private static AuditEntry entryAt(LocalDateTime recordedAt) {
        return new AuditEntry(recordedAt, AuditAction.CLOCK_EVENT_REGISTERED, "EMP-001", "CLOCK_IN at " + recordedAt + " from ATTENDANCE_APP");
    }

    @BeforeEach
    void openAuditTrail() {
        auditTrail = new SqliteAuditTrail(SqliteDatabase.openWithSchema(temporaryFolder.resolve("presence.db")));
    }

    @Test
    void entriesOfThePeriodIncludeBothOfItsLimits() {
        auditTrail.record(FIRST_OF_DECEMBER);
        auditTrail.record(LAST_MINUTE_OF_NOVEMBER);
        auditTrail.record(FIRST_OF_NOVEMBER);
        assertEquals(List.of(FIRST_OF_NOVEMBER, LAST_MINUTE_OF_NOVEMBER), auditTrail.entriesIn(NOVEMBER));
    }

    @Test
    void periodWithoutChangesHasNoEntries() {
        auditTrail.record(FIRST_OF_DECEMBER);
        assertEquals(List.of(), auditTrail.entriesIn(NOVEMBER));
    }
}
