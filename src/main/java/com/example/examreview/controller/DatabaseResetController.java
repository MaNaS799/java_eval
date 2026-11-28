package com.example.examreview.controller;

import com.example.examreview.service.DatabaseResetService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class DatabaseResetController {

    private final DatabaseResetService databaseResetService;

    public DatabaseResetController(DatabaseResetService databaseResetService) {
        this.databaseResetService = databaseResetService;
    }

    @GetMapping(value = "/reset-db", produces = MediaType.TEXT_PLAIN_VALUE)
    public String resetDatabase() {
        databaseResetService.resetToOriginalSeed();
        return "SUCCESS: The database has been reset to its original seed state!\n\n" +
                "Restored Original Users:\n" +
                "  • Admin:   admin@example.com   / admin123\n" +
                "  • Faculty: faculty@example.com / faculty123\n" +
                "  • Student: student@example.com / student123\n" +
                "  • Student: alice@example.com   / alice123\n\n" +
                "Restored Original Exam:\n" +
                "  • Data Structures Mid-Semester Examination (5 questions, seeded marks, 1 pending request)\n\n" +
                "All manually created test accounts and IDs have been completely removed.";
    }
}
