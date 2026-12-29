package com.fairoptima.ai;

import com.fairoptima.exception.AiException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Kullanıcı başına model çağrısı sınırı (kayan pencere). Sayaç bellektedir:
 * uygulama yeniden başlayınca sıfırlanır ve tek uygulama kopyası varsayılır.
 */
@Component
public class AiQuota {

    private final int maxCalls;
    private final Duration window;
    private final Clock clock;
    private final Map<String, Deque<Instant>> calls = new ConcurrentHashMap<>();

    @Autowired
    public AiQuota(@Value("${app.ai.quota.max-calls}") int maxCalls,
                   @Value("${app.ai.quota.window}") Duration window) {
        this(maxCalls, window, Clock.systemUTC());
    }

    AiQuota(int maxCalls, Duration window, Clock clock) {
        this.maxCalls = maxCalls;
        this.window = window;
        this.clock = clock;
    }

    /** Çağrıyı sayar; sınır dolmuşsa 429 fırlatır. compute, aynı kullanıcının eşzamanlı isteklerini sıraya koyar. */
    public void consume(String subject) {
        Instant now = clock.instant();
        calls.compute(subject, (key, previous) -> {
            Deque<Instant> recent = previous == null ? new ArrayDeque<>() : previous;
            while (!recent.isEmpty() && !recent.peekFirst().plus(window).isAfter(now)) {
                recent.pollFirst();
            }
            if (recent.size() >= maxCalls) {
                long wait = Duration.between(now, recent.peekFirst().plus(window)).toSeconds() + 1;
                throw AiException.quotaExceeded(wait);
            }
            recent.addLast(now);
            return recent;
        });
    }
}
