package com.sliit.feedback.analysis;

import java.util.List;

/**
 * Short, explainable summary points calculated from aggregated answers.
 *
 * @param strengths highest-scoring sections
 * @param improvementAreas lowest-scoring sections
 */
public record FeedbackInsights(List<String> strengths, List<String> improvementAreas) {
    /** Copies both lists so the summary cannot be changed by a caller. */
    public FeedbackInsights {
        strengths = List.copyOf(strengths);
        improvementAreas = List.copyOf(improvementAreas);
    }
}
