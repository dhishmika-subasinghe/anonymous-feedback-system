package com.sliit.feedback.analysis;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.OptionalDouble;

/** Session-level section scores, overall score, response count, and participation rate. */
public record AnalysisSummary(long responseCount, int enrolment, double responseRatePercent,
                              OptionalDouble overallScore, Map<String, Double> sectionScores) {
    /** Copies the section score map and normalizes an absent overall score. */
    public AnalysisSummary {
        overallScore = overallScore == null ? OptionalDouble.empty() : overallScore;
        sectionScores = Collections.unmodifiableMap(new LinkedHashMap<>(sectionScores));
    }
}
