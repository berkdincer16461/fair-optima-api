package com.fairoptima.identity.config;

import com.fairoptima.identity.service.DataSeedService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private final DataSeedService dataSeedService;
    private final boolean enabled;

    public DataInitializer(DataSeedService dataSeedService, @Value("${app.seed.enabled}") boolean enabled) {
        this.dataSeedService = dataSeedService;
        this.enabled = enabled;
    }

    @Override
    public void run(String... args) {
        if (enabled) {
            dataSeedService.seedIfEmpty();
        }
    }
}
