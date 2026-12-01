package com.sliit.feedback.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Settings read from application.properties (NFR: nothing is hard-coded).
 *
 * @param minResponses minimum number of responses before a report may be produced (FR15)
 * @param reportDir    folder where generated report files are stored
 */
@ConfigurationProperties(prefix = "feedback")
public record AppSettings(int minResponses, String reportDir) {
}
