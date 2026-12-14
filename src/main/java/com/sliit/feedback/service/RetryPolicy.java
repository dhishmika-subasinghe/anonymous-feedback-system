package com.sliit.feedback.service;

import com.sliit.feedback.domain.report.Report;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/** Small, configurable retry limit for report email delivery. */
@Component
public class RetryPolicy {
    private final int maxAttempts;

    public RetryPolicy(@Value("${feedback.mail.retry.max-attempts}") int maxAttempts) {
        if (maxAttempts < 1) throw new IllegalArgumentException("At least one email attempt must be allowed");
        this.maxAttempts = maxAttempts;
    }

    /** Checks whether another send can be attempted. */
    public boolean canRetry(Report report) { return report.getDeliveryAttempts() < maxAttempts; }
    /** @return the configured maximum number of attempts */
    public int getMaxAttempts() { return maxAttempts; }
}
