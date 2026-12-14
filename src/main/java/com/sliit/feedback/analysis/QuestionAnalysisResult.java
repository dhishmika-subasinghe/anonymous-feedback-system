package com.sliit.feedback.analysis;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Aggregated result for one question; contains no response identifier.
 *
 * @param questionId question identifier
 * @param questionText displayed question text
 * @param section report section label
 * @param questionType selected question type
 * @param answerCount number of non-empty answers
 * @param ratingStatistics rating measures, when this is a rating question
 * @param answerDistribution count of each selected answer
 * @param textAnswers free-text answers after common identifier masking
 * @param commentAnalysis optional keyword and sentiment summary
 */
public record QuestionAnalysisResult(long questionId, String questionText, String section, String questionType,
                                     long answerCount, Optional<RatingStatistics> ratingStatistics,
                                     Map<String, Long> answerDistribution, List<String> textAnswers,
                                     Optional<CommentAnalysis> commentAnalysis) {
    /** Keeps existing rating and choice strategies concise.
     * @param questionId question identifier
     * @param questionText displayed question text
     * @param section report section label
     * @param questionType selected question type
     * @param answerCount number of non-empty answers
     * @param ratingStatistics rating measures, when this is a rating question
     * @param answerDistribution count of each selected answer
     * @param textAnswers free-text answers after common identifier masking
     */
    public QuestionAnalysisResult(long questionId, String questionText, String section, String questionType,
                                  long answerCount, Optional<RatingStatistics> ratingStatistics,
                                  Map<String, Long> answerDistribution, List<String> textAnswers) {
        this(questionId, questionText, section, questionType, answerCount, ratingStatistics,
                answerDistribution, textAnswers, Optional.empty());
    }

    /** Copies maps and comments to prevent callers changing the result.
     * @param questionId question identifier
     * @param questionText displayed question text
     * @param section report section label
     * @param questionType selected question type
     * @param answerCount number of non-empty answers
     * @param ratingStatistics rating measures, when available
     * @param answerDistribution count of each selected answer
     * @param textAnswers free-text answers after common identifier masking
     * @param commentAnalysis optional keyword and sentiment summary
     */
    public QuestionAnalysisResult {
        ratingStatistics = ratingStatistics == null ? Optional.empty() : ratingStatistics;
        commentAnalysis = commentAnalysis == null ? Optional.empty() : commentAnalysis;
        answerDistribution = Collections.unmodifiableMap(new LinkedHashMap<>(answerDistribution));
        textAnswers = List.copyOf(textAnswers);
    }
}
