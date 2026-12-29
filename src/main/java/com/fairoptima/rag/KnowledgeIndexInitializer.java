package com.fairoptima.rag;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/** Dizini açılıştan sonra arka planda günceller. Model kapalıysa uygulama yine açılır. */
@Component
public class KnowledgeIndexInitializer {

    private static final Logger log = LoggerFactory.getLogger(KnowledgeIndexInitializer.class);

    private final KnowledgeIndex index;
    private final boolean enabled;

    public KnowledgeIndexInitializer(KnowledgeIndex index, @Value("${app.rag.index-on-startup}") boolean enabled) {
        this.index = index;
        this.enabled = enabled;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void onReady() {
        if (!enabled) return;
        Thread.ofPlatform().name("belge-dizini").daemon().start(() -> {
            try {
                index.refresh();
            } catch (RuntimeException ex) {
                log.warn("Belge dizini olusturulamadi, ilk soruda yeniden denenecek: {}", ex.getClass().getSimpleName());
            }
        });
    }
}
