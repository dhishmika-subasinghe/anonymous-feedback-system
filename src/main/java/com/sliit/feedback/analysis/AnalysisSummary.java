package com.sliit.feedback.analysis;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.OptionalDouble;

/**
 * Session-level section scores, overall score, response count, and participation rate.
 *
 * @param responseCount number of anonymous responses
 * @param enrolment students enrolled in the module
 * @param responseRatePercent percentage of enrolment that responded
 * @param overallScore optional mean across rating questions
 * @param sectionScores mean score for each report section
 */
public record AnalysisSummary(long responseCount, int enrolment, double responseRatePercent,
                              OptionalDouble overallScore, Map<String, Double> sectionScores) {
    /** Copies the section score map and normalizes an absent overall score. */
    public AnalysisSummary {
        overallScore = overallScore == null ? OptionalDouble.empty() : overallScore;
        sectionScores = Collections.unmodifiableMap(new LinkedHashMap<>(sectionScores));
    }
}
