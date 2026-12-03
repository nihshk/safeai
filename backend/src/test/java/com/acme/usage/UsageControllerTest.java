package com.acme.usage;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
class UsageControllerTest {
    private final UsageRepository repository = new UsageRepository(new ObjectMapper());
    private final UsageController controller = new UsageController(repository, new UsageSanitizer());

    @Test void returnsOnlyRecordsInsideRequestedDateRange() {
        LocalDate from = LocalDate.parse("2026-10-28");
        LocalDate to = LocalDate.parse("2026-10-29");
        var result = controller.getUsage(null, from, to);
        @SuppressWarnings("unchecked") List<UsageRecord> records = (List<UsageRecord>) result.get("records");
        assertEquals(16, records.size());
        assertTrue(records.stream().allMatch(row -> !row.date().isBefore(from) && !row.date().isAfter(to)));
    }

    @Test void rejectsInvertedAndUnavailableDateRanges() {
        assertThrows(IllegalArgumentException.class, () -> controller.getUsage(null, LocalDate.parse("2026-10-20"), LocalDate.parse("2026-10-10")));
        assertThrows(IllegalArgumentException.class, () -> controller.getUsage(null, LocalDate.parse("2026-09-30"), LocalDate.parse("2026-10-10")));
    }
}
