package com.acme.usage;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.*;

@RestController
@RequestMapping("/api/usage")
public class UsageController {
    private final UsageRepository repository;
    private final UsageSanitizer sanitizer;
    public UsageController(UsageRepository repository, UsageSanitizer sanitizer) { this.repository = repository; this.sanitizer = sanitizer; }

    @GetMapping
    public Map<String, Object> getUsage(@RequestParam(required = false) List<String> service,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        LocalDate end = to == null ? repository.latestDate() : to;
        LocalDate start = from == null ? repository.earliestDate() : from;
        if (start.isAfter(end)) throw new IllegalArgumentException("from must be on or before to");
        if (start.isBefore(repository.earliestDate()) || end.isAfter(repository.latestDate())) throw new IllegalArgumentException("Date range is outside the available dataset");
        List<String> services = service == null || service.isEmpty() ? repository.services() : service.stream().filter(repository.services()::contains).distinct().toList();
        List<UsageRecord> data = sanitizer.sanitize(repository.findAll(), services, start, end);
        return Map.of("from", start, "to", end, "availableFrom", repository.earliestDate(), "availableTo", repository.latestDate(), "services", repository.services(), "records", data);
    }
}
