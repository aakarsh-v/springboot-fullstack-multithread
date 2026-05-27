package com.atm;

import java.time.Instant;

public record TimelineEvent(
        String customerName,
        String threadName,
        Instant startedAt,
        Instant finishedAt,
        boolean success,
        long durationMs,
        int executionOrder
) {}
