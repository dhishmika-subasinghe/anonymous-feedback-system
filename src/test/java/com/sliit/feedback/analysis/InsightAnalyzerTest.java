package com.sliit.feedback.analysis;

import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.OptionalDouble;

import static org.junit.jupiter.api.Assertions.assertEquals;

class InsightAnalyzerTest {
    @Test
    void ranksHighAndLowSectionsAndCapsEachListAtThree() {
        Map<String, Double> scores = new LinkedHashMap<>();
        scores.put("LECTURER", 4.8);
        scores.put("MODULE", 4.2);
        scores.put("ATTENDANCE", 4.0);
        scores.put("WORKLOAD", 2.0);
        scores.put("RESOURCES", 2.8);
        scores.put("PACE", 3.0);
        AnalysisSummary summary = new AnalysisSummary(12, 20, 60, OptionalDouble.of(3.5), scores);

        FeedbackInsights result = new InsightAnalyzer().analyze(List.of(), summary);

        assertEquals(3, result.strengths().size());
        assertEquals("LECTURER (average 4.80/5)", result.strengths().get(0));
        assertEquals(3, result.improvementAreas().size());
        assertEquals("WORKLOAD (average 2.00/5)", result.improvementAreas().get(0));
    }
}
