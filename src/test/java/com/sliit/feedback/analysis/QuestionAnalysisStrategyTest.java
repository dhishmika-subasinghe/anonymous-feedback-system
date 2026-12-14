package com.sliit.feedback.analysis;

import com.sliit.feedback.domain.question.MultipleChoiceQuestion;
import com.sliit.feedback.domain.question.RatingQuestion;
import com.sliit.feedback.domain.question.TextQuestion;
import com.sliit.feedback.exception.ValidationException;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;

class QuestionAnalysisStrategyTest {

    @Test
    void ratingStrategyCalculatesSummaryAndCanBeSelectedByQuestionType() {
        RatingQuestion question = new RatingQuestion("Rate this module", true);
        question.setId(4);
        RatingAnalysis strategy = new RatingAnalysis(new StatisticsCalculator());

        assertTrue(strategy.supports(question));
        assertFalse(strategy.supports(new TextQuestion("Comment", false)));
        QuestionAnalysisResult result = strategy.analyze(new QuestionAnalysisInput(question, List.of("2", "4", "4")));

        assertEquals(3, result.answerCount());
        assertEquals(10.0 / 3.0, result.ratingStatistics().orElseThrow().mean(), 0.0001);
        assertEquals(2L, result.answerDistribution().get("4"));
        assertThrows(ValidationException.class,
                () -> strategy.analyze(new QuestionAnalysisInput(question, List.of("not a rating"))));
    }

    @Test
    void multipleChoiceStrategyCountsEachOptionAndIgnoresBlankOptionalAnswers() {
        MultipleChoiceQuestion question = new MultipleChoiceQuestion("Choose a pace", false,
                List.of("Slow", "Right", "Fast"));
        question.setId(8);
        MultipleChoiceAnalysis strategy = new MultipleChoiceAnalysis();
        QuestionAnalysisResult result = strategy.analyze(
                new QuestionAnalysisInput(question, List.of("Fast", "Right", "", "Fast")));

        assertTrue(strategy.supports(question));
        assertEquals(3, result.answerCount());
        assertEquals(2L, result.answerDistribution().get("Fast"));
        assertEquals(0L, result.answerDistribution().get("Slow"));
        assertThrows(ValidationException.class,
                () -> strategy.analyze(new QuestionAnalysisInput(question, List.of("Unknown"))));
    }

    @Test
    void textStrategyPassesOnlyNonEmptyCommentsToCommentAnalysis() {
        TextQuestion question = new TextQuestion("Comment", false);
        question.setId(9);
        QuestionAnalysisResult result = new TextAnalysis(new CommentAnalyzer("helpful,clear", "poor,confusing")).analyze(
                new QuestionAnalysisInput(question, List.of("Clear lectures", "", "  Helpful notes  ")));
        assertEquals(2, result.answerCount());
        assertEquals(List.of("Clear lectures", "Helpful notes"), result.textAnswers());
    }
}
