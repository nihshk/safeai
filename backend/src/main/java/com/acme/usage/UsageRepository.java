package com.acme.usage;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Repository;
import java.io.IOException;
import java.time.LocalDate;
import java.util.*;

@Repository
public class UsageRepository {
    private final List<UsageRecord> records;
    private final List<String> services;

    private static final class Aggregate {
        long requests;
        long errors;
        double cost;
        Long latency;
        final Set<String> regions = new HashSet<>();
    }

    public UsageRepository(ObjectMapper mapper) {
        Map<String, Map<LocalDate, Aggregate>> grouped = new HashMap<>();
        try {
            JsonNode rows = mapper.readTree(new ClassPathResource("service-usage.json").getInputStream());
            for (JsonNode row : rows) {
                String service = row.path("service").asText().trim().toLowerCase(Locale.ROOT);
                LocalDate date = LocalDate.parse(row.path("date").asText());
                Aggregate aggregate = grouped.computeIfAbsent(service, ignored -> new HashMap<>()).computeIfAbsent(date, ignored -> new Aggregate());
                aggregate.requests += row.path("requests").asLong();
                aggregate.errors += row.path("errors").asLong();
                aggregate.cost += row.path("cost_usd").asDouble();
                JsonNode latencyNode = row.get("p95_ms");
                if (latencyNode != null && !latencyNode.isNull()) {
                    long latency = latencyNode.asLong();
                    aggregate.latency = aggregate.latency == null ? latency : Math.max(aggregate.latency, latency);
                }
                aggregate.regions.add(row.path("region").asText());
            }
        } catch (IOException ex) {
            throw new IllegalStateException("Could not load service-usage.json", ex);
        }
        this.services = grouped.keySet().stream().sorted().toList();
        List<UsageRecord> loaded = new ArrayList<>();
        grouped.forEach((service, days) -> days.forEach((date, aggregate) -> {
            double rate = aggregate.requests == 0 ? 0 : aggregate.errors * 100.0 / aggregate.requests;
            loaded.add(new UsageRecord(service, date, aggregate.requests, aggregate.errors, rate, aggregate.latency, aggregate.cost, aggregate.regions.size(), false));
        }));
        this.records = List.copyOf(loaded);
    }

    public List<UsageRecord> findAll() { return records; }
    public List<String> services() { return services; }
    public LocalDate latestDate() { return records.stream().map(UsageRecord::date).max(LocalDate::compareTo).orElseThrow(); }
    public LocalDate earliestDate() { return records.stream().map(UsageRecord::date).min(LocalDate::compareTo).orElseThrow(); }
}
