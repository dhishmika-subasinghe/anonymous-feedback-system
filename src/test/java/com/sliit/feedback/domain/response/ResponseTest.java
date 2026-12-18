package com.sliit.feedback.domain.response;

import com.sliit.feedback.exception.ValidationException;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ResponseTest {

    @Test
    void responseKeepsOnlySessionDateAndAnswers() {
        Response response = new Response(7, LocalDate.of(2026, 12, 14),
                List.of(new Answer("3", "  Clear explanations  ")));

        assertEquals(7, response.getSessionId());
        assertEquals(LocalDate.of(2026, 12, 14), response.getSubmittedDate());
        assertEquals("Clear explanations", response.getAnswers().get(0).getAnswerValue());
    }

    @Test
    void responseDefensivelyCopiesItsAnswerList() {
        List<Answer> answers = new ArrayList<>();
        answers.add(new Answer("3", "Good"));
        Response response = new Response(7, LocalDate.of(2026, 12, 14), answers);

        answers.clear();

        assertEquals(1, response.getAnswers().size());
        assertThrows(UnsupportedOperationException.class,
                () -> response.getAnswers().add(new Answer("4", "Another answer")));
    }

    @Test
    void responseRejectsInvalidOrDuplicateAnswers() {
        assertThrows(ValidationException.class,
                () -> new Response(0, LocalDate.of(2026, 12, 14), List.of(new Answer("3", "Answer"))));
        assertThrows(ValidationException.class,
                () -> new Response(7, null, List.of(new Answer("3", "Answer"))));
        assertThrows(ValidationException.class,
                () -> new Response(7, LocalDate.of(2026, 12, 14), List.of()));
        assertThrows(ValidationException.class,
                () -> new Response(7, LocalDate.of(2026, 12, 14),
                        List.of(new Answer("3", "One"), new Answer("3", "Two"))));
    }

    @Test
    void answerRejectsInvalidQuestionIdsAndOversizedText() {
        assertThrows(ValidationException.class, () -> new Answer("", "Answer"));
        assertThrows(ValidationException.class,
                () -> new Answer("3", "x".repeat(1001)));
    }
}
