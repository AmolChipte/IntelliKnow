package com.intelliknow;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.util.TimeZone;

@SpringBootApplication
public class IntelliKnowApplication {

    // Starts the backend
    public static void main(String[] args) {
        // Windows uses the old name "Asia/Calcutta" and PostgreSQL in Docker does not know it
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));

        SpringApplication.run(IntelliKnowApplication.class, args);
    }
}
