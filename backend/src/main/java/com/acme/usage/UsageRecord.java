package com.acme.usage;

import java.time.LocalDate;

public record UsageRecord(String service, LocalDate date, Long requests, Long errors, Double errorRate, Long latencyMs, Double costUsd, int regions, boolean anomaly) {}
