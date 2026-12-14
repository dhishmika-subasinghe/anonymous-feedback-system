package com.sliit.feedback.domain;

import com.sliit.feedback.domain.question.MultipleChoiceQuestion;
import com.sliit.feedback.domain.question.Question;
import com.sliit.feedback.domain.question.QuestionFactory;
import com.sliit.feedback.domain.question.RatingQuestion;
import com.sliit.feedback.domain.question.TextQuestion;
import com.sliit.feedback.exception.ValidationException;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

class QuestionFactoryTest {

    @Test
    void createsRatingAndTextQuestionsFromTypeNames() {
        Question rating = QuestionFactory.create(" rating ", "Clear explanations?", true, null);
        Question text = QuestionFactory.create("TEXT", "Comments", false, null);

        assertInstanceOf(RatingQuestion.class, rating);
        assertInstanceOf(TextQuestion.class, text);
        assertEquals("RATING", rating.getType());
        assertEquals("TEXT", text.getType());
    }

    @Test
    void splitsMultipleChoiceOptionsAndTrimsWhitespace() {
        Question question = QuestionFactory.create(
                "MULTIPLE_CHOICE", "Preferred pace?", true, "  Slow, Medium\nFast  ");

        assertInstanceOf(MultipleChoiceQuestion.class, question);
        assertEquals(List.of("Slow", "Medium", "Fast"),
                ((MultipleChoiceQuestion) question).getOptions());
    }

    @Test
    void rejectsMissingUnknownAndInvalidQuestionTypes() {
        assertThrows(ValidationException.class,
                () -> QuestionFactory.create(null, "Question text", true, null));
        assertThrows(ValidationException.class,
                () -> QuestionFactory.create("unknown", "Question text", true, null));
        assertThrows(ValidationException.class,
                () -> QuestionFactory.create("MULTIPLE_CHOICE", "Question text", true, "Yes,Yes"));
    }
}
