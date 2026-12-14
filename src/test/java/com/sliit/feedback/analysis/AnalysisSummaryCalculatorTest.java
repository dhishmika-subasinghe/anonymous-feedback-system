package com.sliit.feedback.analysis;

import com.sliit.feedback.domain.question.RatingQuestion;
import com.sliit.feedback.exception.ValidationException;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AnalysisSummaryCalculatorTest {

    @Test
    void calculatesWeightedSectionAndOverallScoresAndResponseRate() {
        RatingAnalysis ratingAnalysis = new RatingAnalysis(new StatisticsCalculator());
        RatingQuestion lecturerQuestion = new RatingQuestion("Lecturer clarity", true);
        lecturerQuestion.setSection("LECTURER");
        RatingQuestion moduleQuestion = new RatingQuestion("Module resources", true);
        moduleQuestion.setSection("MODULE");
        QuestionAnalysisResult lecturer = ratingAnalysis.analyze(
                new QuestionAnalysisInput(lecturerQuestion, List.of("5", "4", "4")));
        QuestionAnalysisResult module = ratingAnalysis.analyze(
                new QuestionAnalysisInput(moduleQuestion, List.of("3")));

        AnalysisSummary result = new AnalysisSummaryCalculator().calculate(List.of(lecturer, module), 10, 20);

        assertEquals(50.0, result.responseRatePercent(), 0.0001);
        assertEquals(13.0 / 3.0, result.sectionScores().get("LECTURER"), 0.0001);
        assertEquals(3.0, result.sectionScores().get("MODULE"), 0.0001);
        assertEquals(4.0, result.overallScore().orElseThrow(), 0.0001);
    }

    @Test
    void handlesNoRatingsAndRejectsInvalidEnrolment() {
        AnalysisSummaryCalculator calculator = new AnalysisSummaryCalculator();
        AnalysisSummary result = calculator.calculate(List.of(), 0, 30);
        assertTrue(result.overallScore().isEmpty());
        assertTrue(result.sectionScores().isEmpty());
        assertEquals(0.0, result.responseRatePercent());
        assertThrows(ValidationException.class, () -> calculator.calculate(List.of(), 0, 0));
    }
}
