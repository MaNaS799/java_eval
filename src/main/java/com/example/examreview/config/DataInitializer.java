package com.example.examreview.config;

import com.example.examreview.repository.UserRepository;
import com.example.examreview.service.DatabaseResetService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Profile("!test")
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final DatabaseResetService databaseResetService;

    public DataInitializer(UserRepository userRepository,
                           DatabaseResetService databaseResetService) {
        this.userRepository = userRepository;
        this.databaseResetService = databaseResetService;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (userRepository.count() > 0) {
            return;
        }
        databaseResetService.seedData();
    }
}
