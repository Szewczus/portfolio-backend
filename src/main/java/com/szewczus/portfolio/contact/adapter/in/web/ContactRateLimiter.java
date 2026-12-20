package com.szewczus.portfolio.contact.adapter.in.web;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

/** Limits messages per client. Kept in memory, so it resets on restart and works for a single application instance. */
@Component
class ContactRateLimiter {

    private final int maxMessages;
    private final Duration window;
    private final Clock clock;
    private final Map<String, Usage> usages = new HashMap<>();

    @Autowired
    ContactRateLimiter(@Value("${contact.rate-limit.max-messages}") int maxMessages,
                       @Value("${contact.rate-limit.window}") Duration window) {
        this(maxMessages, window, Clock.systemUTC());
    }

    ContactRateLimiter(int maxMessages, Duration window, Clock clock) {
        this.maxMessages = maxMessages;
        this.window = window;
        this.clock = clock;
    }

    /** Counts a message from the client. Returns false if the client has already used up the limit. */
    synchronized boolean tryAcquire(String client) {
        var now = clock.instant();
        // Also keeps the map from growing forever
        usages.values().removeIf(usage -> !now.isBefore(usage.start().plus(window)));

        var usage = usages.getOrDefault(client, new Usage(now, 0));
        if (usage.count() >= maxMessages) {
            return false;
        }
        usages.put(client, new Usage(usage.start(), usage.count() + 1));
        return true;
    }

    private record Usage(Instant start, int count) {
    }
}
