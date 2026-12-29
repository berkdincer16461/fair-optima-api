package com.fairoptima.identity.config;

import com.fairoptima.identity.service.DataSeedService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private final DataSeedService dataSeedService;

    public DataInitializer(DataSeedService dataSeedService) {
        this.dataSeedService = dataSeedService;
    }

    @Override
    public void run(String... args) {
        dataSeedService.seedIfEmpty();
    }
}
