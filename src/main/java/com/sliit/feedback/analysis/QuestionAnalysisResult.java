package com.sliit.feedback.analysis;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Aggregated result for one question; contains no response identifier. */
public record QuestionAnalysisResult(long questionId, String questionText, String section, String questionType,
                                     long answerCount, Optional<RatingStatistics> ratingStatistics,
                                     Map<String, Long> answerDistribution, List<String> textAnswers,
                                     Optional<CommentAnalysis> commentAnalysis) {
    /** Keeps existing rating and choice strategies concise. */
    public QuestionAnalysisResult(long questionId, String questionText, String section, String questionType,
                                  long answerCount, Optional<RatingStatistics> ratingStatistics,
                                  Map<String, Long> answerDistribution, List<String> textAnswers) {
        this(questionId, questionText, section, questionType, answerCount, ratingStatistics,
                answerDistribution, textAnswers, Optional.empty());
    }

    /** Copies maps and comments to prevent callers changing the result. */
    public QuestionAnalysisResult {
        ratingStatistics = ratingStatistics == null ? Optional.empty() : ratingStatistics;
        commentAnalysis = commentAnalysis == null ? Optional.empty() : commentAnalysis;
        answerDistribution = Collections.unmodifiableMap(new LinkedHashMap<>(answerDistribution));
        textAnswers = List.copyOf(textAnswers);
    }
}
