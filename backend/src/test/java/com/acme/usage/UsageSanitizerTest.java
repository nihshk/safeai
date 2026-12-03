package com.acme.usage;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
class UsageSanitizerTest {
    @Test void fillsMissingDaysCapsOutliersAndClampsNegativeValues() {
        LocalDate from = LocalDate.of(2026, 1, 1);
        var rows = List.of(new UsageRecord("payments-api", from, 9_000_000L, 20L, 0.1, 90_000L, -25.0, 2, false), new UsageRecord("payments-api", from.plusDays(2), 100L, 200L, 200.0, null, 3.0, 1, false));
        var result = new UsageSanitizer().sanitize(rows, List.of("payments-api"), from, from.plusDays(2));
        assertEquals(3, result.size());
        assertEquals(2_000_000L, result.get(0).requests()); assertEquals(20L, result.get(0).errors()); assertEquals(5_000L, result.get(0).latencyMs()); assertEquals(0.0, result.get(0).costUsd()); assertTrue(result.get(0).anomaly());
        assertTrue(result.get(1).anomaly()); assertEquals(2_000_000L, result.get(1).requests());
        assertEquals(100L, result.get(2).requests()); assertEquals(100L, result.get(2).errors()); assertTrue(result.get(2).anomaly());
    }
}
