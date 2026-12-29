package com.fairoptima.ai;

import com.fairoptima.exception.AiException;
import org.junit.jupiter.api.Test;

import java.time.*;

import static org.junit.jupiter.api.Assertions.*;

class AiQuotaTest {

    private Instant now = Instant.parse("2027-01-01T00:00:00Z");
    private final Clock clock = new Clock() {
        @Override public ZoneId getZone() { return ZoneOffset.UTC; }
        @Override public Clock withZone(ZoneId zone) { return this; }
        @Override public Instant instant() { return now; }
    };
    private final AiQuota quota = new AiQuota(2, Duration.ofMinutes(1), clock);

    @Test
    void limitIsPerUser_andRenewsAfterWindow() {
        quota.consume("a");
        now = now.plusSeconds(20);
        quota.consume("a");

        AiException ex = assertThrows(AiException.class, () -> quota.consume("a"));
        assertEquals(429, ex.getStatus().value());
        assertEquals(41, ex.getRetryAfterSeconds());
        assertDoesNotThrow(() -> quota.consume("b"));

        now = now.plusSeconds(40); // ilk çağrı pencereden çıktı, ikincisi hâlâ içinde
        quota.consume("a");
        assertThrows(AiException.class, () -> quota.consume("a"));
    }
}
