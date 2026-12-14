package com.sliit.feedback.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Settings that are read from application.properties.
 * Nothing is typed inside the code, we only read it from the file,
 * so we can change a setting without changing the code.
 */
@Component
public class AppSettings {

    /** Creates a settings holder populated by Spring. */
    public AppSettings() { }

    // reads feedback.min-responses from application.properties (5 if it is missing)
    @Value("${feedback.min-responses:5}")
    private int minResponses;

    // reads feedback.report-dir from application.properties
    @Value("${feedback.report-dir:./reports}")
    private String reportDir;

    /** Returns the configured minimum response count.
     * @return minimum responses required
     */
    public int getMinResponses() {
        return minResponses;
    }

    /** Returns the configured report output directory.
     * @return report directory path
     */
    public String getReportDir() {
        return reportDir;
    }
}
