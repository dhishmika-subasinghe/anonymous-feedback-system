package com.sliit.feedback.analysis;

import java.util.List;

/** Short, explainable summary points calculated from aggregated answers. */
public record FeedbackInsights(List<String> strengths, List<String> improvementAreas) {
    public FeedbackInsights {
        strengths = List.copyOf(strengths);
        improvementAreas = List.copyOf(improvementAreas);
    }
}
