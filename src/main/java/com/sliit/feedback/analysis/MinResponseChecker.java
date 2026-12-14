package com.sliit.feedback.analysis;

import com.sliit.feedback.domain.session.FeedbackSession;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/** Applies both the system-wide privacy floor and the session's chosen minimum. */
@Service
public class MinResponseChecker {
    private final int configuredMinimum;

    /** Creates the checker with the system-wide minimum response setting.
     * @param configuredMinimum system-wide privacy minimum
     * @throws IllegalArgumentException when the minimum is less than one
     */
    public MinResponseChecker(@Value("${feedback.min-responses}") int configuredMinimum) {
        if (configuredMinimum < 1) throw new IllegalArgumentException("Minimum responses must be positive");
        this.configuredMinimum = configuredMinimum;
    }

    /** Returns a report decision without including any respondent information.
     * @param session session whose configured minimum also applies
     * @param responseCount number of anonymous responses received
     * @return whether the report threshold has been met and the required count
     * @throws IllegalArgumentException when the session is missing or count is negative
     */
    public ReportReadiness check(FeedbackSession session, long responseCount) {
        if (session == null) throw new IllegalArgumentException("Session is required");
        if (responseCount < 0) throw new IllegalArgumentException("Response count cannot be negative");
        int required = Math.max(configuredMinimum, session.getMinResponses());
        boolean eligible = responseCount >= required;
        return new ReportReadiness(eligible, responseCount, required,
                eligible ? "Minimum response threshold met" : "Insufficient responses; report is withheld");
    }
}
