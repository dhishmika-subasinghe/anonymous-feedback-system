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

    /** Creates the Spring Boot application entry point. */
    public FeedbackApplication() { }

    /** Starts the application.
     * @param args command-line arguments
     */
    public static void main(String[] args) {
        SpringApplication.run(FeedbackApplication.class, args);
    }
}
