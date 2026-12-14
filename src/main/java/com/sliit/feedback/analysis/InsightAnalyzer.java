package com.sliit.feedback.analysis;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

/** Turns section averages and frequent sentiment words into up to three summary points. */
@Service
public class InsightAnalyzer {
    /** Creates the stateless insight analyzer. */
    public InsightAnalyzer() { }

    /** Selects high-scoring areas as strengths and low-scoring areas for improvement.
     * @param questions analyzed question results
     * @param summary overall score summary
     * @return strengths and improvement suggestions
     */
    public FeedbackInsights analyze(List<QuestionAnalysisResult> questions, AnalysisSummary summary) {
        List<Map.Entry<String, Double>> sections = new ArrayList<>(summary.sectionScores().entrySet());
        List<String> strengths = new ArrayList<>(sections.stream().filter(entry -> entry.getValue() >= 4.0)
                .sorted(Map.Entry.<String, Double>comparingByValue(Comparator.reverseOrder()))
                .limit(3).map(entry -> entry.getKey() + " (average " + format(entry.getValue()) + "/5)").toList());
        List<String> improvements = new ArrayList<>(sections.stream().filter(entry -> entry.getValue() <= 3.0)
                .sorted(Map.Entry.comparingByValue()).limit(3)
                .map(entry -> entry.getKey() + " (average " + format(entry.getValue()) + "/5)").toList());

        Map<String, Long> positiveWords = new java.util.LinkedHashMap<>();
        Map<String, Long> negativeWords = new java.util.LinkedHashMap<>();
        for (QuestionAnalysisResult result : questions == null ? List.<QuestionAnalysisResult>of() : questions) {
            result.commentAnalysis().ifPresent(comments -> {
                if (comments.sentiment().equals("POSITIVE")) positiveWords.merge(result.questionText(), comments.commentCount(), Long::sum);
                if (comments.sentiment().equals("NEGATIVE")) negativeWords.merge(result.questionText(), comments.commentCount(), Long::sum);
            });
        }
        positiveWords.entrySet().stream().sorted(Map.Entry.<String, Long>comparingByValue(Comparator.reverseOrder()))
                .map(entry -> "Positive comments for: " + entry.getKey()).filter(value -> !strengths.contains(value))
                .limit(3L - strengths.size()).forEach(strengths::add);
        negativeWords.entrySet().stream().sorted(Map.Entry.<String, Long>comparingByValue(Comparator.reverseOrder()))
                .map(entry -> "Review comments for: " + entry.getKey()).limit(3L - improvements.size()).forEach(improvements::add);
        return new FeedbackInsights(strengths, improvements);
    }

    private String format(double value) { return String.format(java.util.Locale.ROOT, "%.2f", value); }
}
