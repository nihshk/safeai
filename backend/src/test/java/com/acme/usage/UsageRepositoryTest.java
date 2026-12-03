package com.acme.usage;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;
class UsageRepositoryTest {
    @Test void loadsAndNormalizesAttachedDataset() {
        var repository = new UsageRepository(new ObjectMapper());
        assertEquals(8, repository.services().size());
        assertEquals(239, repository.findAll().size());
        assertEquals(LocalDate.parse("2026-10-01"), repository.earliestDate());
        assertEquals(LocalDate.parse("2026-10-30"), repository.latestDate());
        assertTrue(repository.services().contains("payments-api"));
    }
}
