package com.sliit.feedback.domain;

import com.sliit.feedback.domain.question.MultipleChoiceQuestion;
import com.sliit.feedback.domain.question.Question;
import com.sliit.feedback.domain.question.RatingQuestion;
import com.sliit.feedback.domain.question.TextQuestion;
import com.sliit.feedback.exception.ValidationException;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class QuestionTest {

    @Test
    void emptyTextIsRejected() {
        assertThrows(ValidationException.class, () -> new RatingQuestion("  ", true));
    }

    @Test
    void ratingAcceptsOneToFiveOnly() {
        Question q = new RatingQuestion("Explains well?", true);
        assertDoesNotThrow(() -> q.validateAnswer("1"));
        assertDoesNotThrow(() -> q.validateAnswer("5"));
        assertThrows(ValidationException.class, () -> q.validateAnswer("0"));
        assertThrows(ValidationException.class, () -> q.validateAnswer("6"));
        assertThrows(ValidationException.class, () -> q.validateAnswer("abc"));
    }

    @Test
    void mandatoryQuestionRejectsEmptyAnswer() {
        Question q = new RatingQuestion("Explains well?", true);
        assertThrows(ValidationException.class, () -> q.validateAnswer(""));
    }

    @Test
    void optionalQuestionAcceptsEmptyAnswer() {
        Question q = new TextQuestion("Comments", false);
        assertDoesNotThrow(() -> q.validateAnswer(""));
    }

    @Test
    void multipleChoiceNeedsTwoOptionsAndChecksAnswer() {
        assertThrows(ValidationException.class,
                () -> new MultipleChoiceQuestion("Workload?", true, Arrays.asList("Light")));
        Question q = new MultipleChoiceQuestion("Workload?", true, Arrays.asList("Light", "Heavy"));
        assertDoesNotThrow(() -> q.validateAnswer("Heavy"));
        assertThrows(ValidationException.class, () -> q.validateAnswer("Medium"));
    }
}
