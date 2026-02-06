package com.example.backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.test.context.ActiveProfiles;

@SpringBootApplication
@ActiveProfiles("test")
public class DevelopmentApplication {

    public static void main(String[] args) {
        SpringApplication.run(DevelopmentApplication.class, args);

        System.out.println("\n========================================");
        System.out.println("Development Environment Started");
        System.out.println("Backend running on: http://localhost:8080");
        System.out.println("Auth Server running on: http://localhost:9000");
        System.out.println("Database: H2 (in-memory)");
        System.out.println("========================================\n");
    }

}
