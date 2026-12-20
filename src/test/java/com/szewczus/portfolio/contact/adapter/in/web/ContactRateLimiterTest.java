package com.szewczus.portfolio.contact.adapter.in.web;

import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ContactRateLimiterTest {

    private static final Instant NOW = Instant.parse("2026-01-01T12:00:00Z");

    private final Clock clock = mock(Clock.class);
    private final ContactRateLimiter limiter = new ContactRateLimiter(2, Duration.ofHours(1), clock);

    @Test
    void limitsEachClientSeparatelyUntilTheWindowEnds() {
        when(clock.instant()).thenReturn(NOW);
        assertThat(limiter.tryAcquire("203.0.113.1")).isTrue();
        assertThat(limiter.tryAcquire("203.0.113.1")).isTrue();
        assertThat(limiter.tryAcquire("203.0.113.1")).isFalse();
        assertThat(limiter.tryAcquire("203.0.113.2")).isTrue();

        when(clock.instant()).thenReturn(NOW.plus(Duration.ofMinutes(59)));
        assertThat(limiter.tryAcquire("203.0.113.1")).isFalse();

        when(clock.instant()).thenReturn(NOW.plus(Duration.ofHours(1)));
        assertThat(limiter.tryAcquire("203.0.113.1")).isTrue();
    }
}
