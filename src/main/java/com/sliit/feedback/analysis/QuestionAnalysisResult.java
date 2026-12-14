package com.sliit.feedback.analysis;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Aggregated result for one question; contains no response identifier. */
public record QuestionAnalysisResult(long questionId, String questionText, String section, String questionType,
                                     long answerCount, Optional<RatingStatistics> ratingStatistics,
                                     Map<String, Long> answerDistribution, List<String> textAnswers) {
    /** Copies maps and comments to prevent callers changing the result. */
    public QuestionAnalysisResult {
        ratingStatistics = ratingStatistics == null ? Optional.empty() : ratingStatistics;
        answerDistribution = Collections.unmodifiableMap(new LinkedHashMap<>(answerDistribution));
        textAnswers = List.copyOf(textAnswers);
    }
}
