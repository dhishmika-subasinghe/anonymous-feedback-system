package com.sliit.feedback.service;

import com.sliit.feedback.domain.session.FeedbackSession;
import com.sliit.feedback.domain.session.SessionStatus;
import com.sliit.feedback.exception.QuestionNotFoundException;
import com.sliit.feedback.exception.SessionNotFoundException;
import com.sliit.feedback.exception.ValidationException;
import com.sliit.feedback.repository.memory.InMemoryQuestionRepository;
import com.sliit.feedback.repository.memory.InMemorySessionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SessionServiceTest {

    private QuestionService questions;
    private SessionService sessions;
    private long question1;
    private long question2;

    // runs before every test: new empty services and two questions
    @BeforeEach
    void setUp() {
        questions = new QuestionService(new InMemoryQuestionRepository());
        sessions = new SessionService(new InMemorySessionRepository(), questions);
        question1 = questions.add("RATING", "Explains well?", true, null).getId();
        question2 = questions.add("TEXT", "Comments", false, null).getId();
    }

    // creates a session that opens tomorrow and closes tomorrow evening
    private FeedbackSession createSession(List<Long> questionIds) {
        LocalDateTime open = LocalDateTime.now().plusDays(1);
        LocalDateTime close = open.plusHours(8);
        return createSession(questionIds, open, close);
    }

    private FeedbackSession createSession(List<Long> questionIds, LocalDateTime open, LocalDateTime close) {
        return sessions.create("EC2943", "OOP", "Dr. Silva", "silva@sliit.lk", "Y2S1 2026",
                open, close, 60, 5, questionIds);
    }

    @Test
    void createSavesScheduledSessionWithQuestions() {
        FeedbackSession session = createSession(Arrays.asList(question1, question2));
        assertTrue(session.getId() > 0);
        assertEquals(SessionStatus.SCHEDULED, session.getStatus());
        assertEquals(2, session.getQuestionCount());
        assertEquals(1, sessions.listAll().size());
    }

    @Test
    void sameQuestionTwiceIsCountedOnce() {
        FeedbackSession session = createSession(Arrays.asList(question1, question1));
        assertEquals(1, session.getQuestionCount());
    }

    @Test
    void sessionWithoutQuestionsIsRejected() {
        assertThrows(ValidationException.class, () -> createSession(new ArrayList<Long>()));
        assertThrows(ValidationException.class, () -> createSession(null));
    }

    @Test
    void inactiveQuestionIsRejected() {
        questions.deactivate(question2);
        assertThrows(ValidationException.class, () -> createSession(Arrays.asList(question1, question2)));
    }

    @Test
    void unknownQuestionIsRejected() {
        assertThrows(QuestionNotFoundException.class, () -> createSession(Arrays.asList(question1, 999L)));
    }

    @Test
    void sessionThatIsAlreadyOverIsRejected() {
        LocalDateTime open = LocalDateTime.now().minusDays(2);
        LocalDateTime close = LocalDateTime.now().minusDays(1);
        assertThrows(ValidationException.class,
                () -> createSession(Arrays.asList(question1), open, close));
    }

    @Test
    void unknownSessionIdThrowsNotFound() {
        assertThrows(SessionNotFoundException.class, () -> sessions.getById(42));
    }
}
