package com.example.backend;

import com.example.backend.config.TestcontainerConfig;
import org.springframework.boot.builder.SpringApplicationBuilder;

public class DevelopmentApplication {

    public static void main(String[] args) {
        new SpringApplicationBuilder(BackendApplication.class)
                .sources(TestcontainerConfig.class)
                .profiles("test")
                .run(args);
    }
}
