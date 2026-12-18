package com.sliit.feedback.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.sliit.feedback.domain.question.MultipleChoiceQuestion;
import com.sliit.feedback.domain.question.Question;
import com.sliit.feedback.domain.question.RatingQuestion;
import com.sliit.feedback.domain.question.TextQuestion;
import com.sliit.feedback.domain.session.FeedbackSession;
import com.sliit.feedback.exception.SessionClosedException;
import com.sliit.feedback.exception.ValidationException;

class ResponseValidatorTest {

    @Test
    void validatesRatingChoiceAndOptionalTextAnswers() {
        QuestionService questions = mock(QuestionService.class);
        Question rating = new RatingQuestion("Rate the module", true); rating.setId(1);
        Question choice = new MultipleChoiceQuestion("Choose a pace", true, List.of("Slow", "Right")); choice.setId(2);
        Question comment = new TextQuestion("Optional comment", false); comment.setId(3);
        when(questions.getById(1)).thenReturn(rating);
        when(questions.getById(2)).thenReturn(choice);
        when(questions.getById(3)).thenReturn(comment);
        FeedbackSession session = openSession(List.of(1L, 2L, 3L));
        ResponseValidator validator = new ResponseValidator(questions);

        var result = validator.validate(session, Map.of(1L, "5", 2L, "Right"));

        assertEquals(3, result.size());
        assertEquals("", result.get(2).getAnswerValue());
        assertThrows(ValidationException.class,
                () -> validator.validate(session, Map.of(1L, "6", 2L, "Right")));
        assertThrows(ValidationException.class,
                () -> validator.validate(session, Map.of(1L, "4", 2L, "Unknown")));
        assertThrows(ValidationException.class,
                () -> validator.validate(session, Map.of(1L, "4", 2L, "Right", 99L, "extra")));
        assertThrows(ValidationException.class,
                () -> validator.validate(session, Map.of(2L, "Right")));
    }

    @Test
    void rejectsClosedOrExpiredSessions() {
        FeedbackSession session = openSession(List.of(1L));
        session.close();
        assertThrows(SessionClosedException.class,
                () -> new ResponseValidator(mock(QuestionService.class)).validate(session, Map.of()));
    }

    private FeedbackSession openSession(List<Long> ids) {
        LocalDateTime now = LocalDateTime.now();
        FeedbackSession session = new FeedbackSession("VALID", "Validation module", "Lecturer",
                "validation@example.test", "Validation semester", now.minusMinutes(1), now.plusMinutes(10), 30, 5);
        session.assignQuestions(ids);
        session.open();
        return session;
    }

        @Test
    void storesTrimmedAnswers() {
        QuestionService questions = mock(QuestionService.class);
        Question rating = new RatingQuestion("Rate the module", true); rating.setId(1);
        when(questions.getById(1)).thenReturn(rating);

        var result = new ResponseValidator(questions).validate(openSession(List.of(1L)), Map.of(1L, " 5 "));

        assertEquals("5", result.get(0).getAnswerValue());
    }
}
