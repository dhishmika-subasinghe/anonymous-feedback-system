package com.sliit.feedback.analysis;

import com.sliit.feedback.exception.ValidationException;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.OptionalDouble;

/** Combines question-level rating results into section and session scores. */
@Service
public class AnalysisSummaryCalculator {

    /** Creates a calculator that combines analysis values without external state. */
    public AnalysisSummaryCalculator() {
    }

    /** Calculates response rate and answer-weighted average scores for each section.
     * @param questionResults results for the selected feedback questions
     * @param responseCount number of submitted responses
     * @param enrolment number of students in the session
     * @return summary containing the response rate and available rating scores
     * @throws ValidationException when counts are outside their allowed range
     */
    public AnalysisSummary calculate(List<QuestionAnalysisResult> questionResults,
                                     long responseCount, int enrolment) {
        if (responseCount < 0 || enrolment < 1) {
            throw new ValidationException("Response count must be non-negative and enrolment must be positive");
        }
        Map<String, double[]> totalsBySection = new LinkedHashMap<>();
        double overallWeightedSum = 0;
        long overallRatingCount = 0;
        if (questionResults != null) {
            for (QuestionAnalysisResult result : questionResults) {
                if (result == null || result.ratingStatistics().isEmpty()) continue;
                RatingStatistics rating = result.ratingStatistics().get();
                if (rating.count() == 0) continue;
                String section = result.section();
                if (section == null || section.isBlank()) section = "GENERAL";
                double[] sectionTotal = totalsBySection.computeIfAbsent(section, ignored -> new double[2]);
                sectionTotal[0] += rating.mean() * rating.count();
                sectionTotal[1] += rating.count();
                overallWeightedSum += rating.mean() * rating.count();
                overallRatingCount += rating.count();
            }
        }
        Map<String, Double> scores = new LinkedHashMap<>();
        totalsBySection.forEach((section, total) -> scores.put(section, total[0] / total[1]));
        OptionalDouble overall = overallRatingCount == 0 ? OptionalDouble.empty()
                : OptionalDouble.of(overallWeightedSum / overallRatingCount);
        double responseRate = responseCount * 100.0 / enrolment;
        return new AnalysisSummary(responseCount, enrolment, responseRate, overall, scores);
    }
}
