package com.sliit.feedback;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Start of the program. Spring Boot starts the web server from here.
 * {@code @EnableScheduling} lets the SessionScheduler run every minute.
 */
@SpringBootApplication
@EnableScheduling
public class FeedbackApplication {

    public static void main(String[] args) {
        SpringApplication.run(FeedbackApplication.class, args);
    }
}
