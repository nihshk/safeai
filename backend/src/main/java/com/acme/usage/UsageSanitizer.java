package com.acme.usage;

import org.springframework.stereotype.Component;
import java.time.LocalDate;
import java.util.*;

@Component
public class UsageSanitizer {
    private static final long MAX_REQUESTS = 2_000_000;
    private static final long MAX_LATENCY = 5_000;
    private static final double MAX_COST = 10_000;

    public List<UsageRecord> sanitize(List<UsageRecord> raw, List<String> services, LocalDate from, LocalDate to) {
        Map<String, Map<LocalDate, UsageRecord>> indexed = new HashMap<>();
        for (UsageRecord r : raw) indexed.computeIfAbsent(r.service(), ignored -> new HashMap<>()).put(r.date(), r);
        List<UsageRecord> clean = new ArrayList<>();
        for (String service : services) {
            Map<LocalDate, UsageRecord> days = indexed.getOrDefault(service, Map.of());
            Long previousRequests = null, previousErrors = null, previousLatency = null;
            Double previousCost = null;
            for (LocalDate date = from; !date.isAfter(to); date = date.plusDays(1)) {
                UsageRecord row = days.get(date);
                boolean anomaly = row == null || row.requests() == null || row.errors() == null || row.latencyMs() == null || row.costUsd() == null;
                long requests = row == null || row.requests() == null ? fallback(previousRequests) : clamp(row.requests(), 0, MAX_REQUESTS);
                long errors = row == null || row.errors() == null ? fallback(previousErrors) : clamp(row.errors(), 0, requests);
                long latency = row == null || row.latencyMs() == null ? fallback(previousLatency) : clamp(row.latencyMs(), 0, MAX_LATENCY);
                double cost = row == null || row.costUsd() == null ? fallback(previousCost) : clamp(row.costUsd(), 0, MAX_COST);
                if (row != null && row.requests() != null && requests != row.requests()) anomaly = true;
                if (row != null && row.errors() != null && errors != row.errors()) anomaly = true;
                if (row != null && row.latencyMs() != null && latency != row.latencyMs()) anomaly = true;
                if (row != null && row.costUsd() != null && cost != row.costUsd()) anomaly = true;
                double rate = requests == 0 ? 0 : errors * 100.0 / requests;
                clean.add(new UsageRecord(service, date, requests, errors, rate, latency, cost, row == null ? 0 : row.regions(), anomaly));
                previousRequests = requests; previousErrors = errors; previousLatency = latency; previousCost = cost;
            }
        }
        return clean;
    }
    private long fallback(Long value) { return value == null ? 0 : value; }
    private double fallback(Double value) { return value == null ? 0 : value; }
    private long clamp(long value, long min, long max) { return Math.max(min, Math.min(max, value)); }
    private double clamp(double value, double min, double max) { return Math.max(min, Math.min(max, value)); }
}
