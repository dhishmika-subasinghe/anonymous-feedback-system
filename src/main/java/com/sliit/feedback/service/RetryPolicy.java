package com.sliit.feedback.service;

import com.sliit.feedback.domain.report.Report;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/** Small, configurable retry limit for report email delivery. */
@Component
public class RetryPolicy {
    private final int maxAttempts;

    /** Creates the retry policy with a configured attempt limit.
     * @param maxAttempts maximum number of delivery attempts
     * @throws IllegalArgumentException when the limit is less than one
     */
    public RetryPolicy(@Value("${feedback.mail.retry.max-attempts}") int maxAttempts) {
        if (maxAttempts < 1) throw new IllegalArgumentException("At least one email attempt must be allowed");
        this.maxAttempts = maxAttempts;
    }

    /** Checks whether another send can be attempted.
     * @param report report with its current attempt count
     * @return true when the report can be retried
     */
    public boolean canRetry(Report report) { return report.getDeliveryAttempts() < maxAttempts; }
    /** Gets the configured maximum number of attempts.
     * @return maximum attempt count
     */
    public int getMaxAttempts() { return maxAttempts; }
}
