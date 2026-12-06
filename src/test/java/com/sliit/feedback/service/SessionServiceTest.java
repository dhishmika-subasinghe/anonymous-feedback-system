package com.sliit.feedback.service;

import com.sliit.feedback.domain.session.FeedbackSession;
import com.sliit.feedback.domain.session.SessionStatus;
import com.sliit.feedback.exception.QuestionNotFoundException;
import com.sliit.feedback.exception.SessionNotFoundException;
import com.sliit.feedback.exception.SessionStateException;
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
    void nullQuestionIdIsRejected() {
        assertThrows(ValidationException.class, () -> createSession(Arrays.asList(question1, null)));
        assertEquals(0, sessions.listAll().size());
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

    @Test
    void editWithUnknownSessionIdThrowsNotFound() {
        LocalDateTime open = LocalDateTime.now().plusDays(2);
        assertThrows(SessionNotFoundException.class, () -> sessions.edit(42, "EC2943", "OOP",
                "Dr. Silva", "silva@sliit.lk", "Y2S1 2026", open, open.plusHours(8),
                60, 5, Arrays.asList(question1)));
    }

    @Test
    void editWithNullCloseTimeIsRejectedWithoutChangingTheSession() {
        FeedbackSession session = createSession(Arrays.asList(question1));
        LocalDateTime open = LocalDateTime.now().plusDays(2);

        assertThrows(ValidationException.class, () -> sessions.edit(session.getId(), "EC2493",
                "Changed name", "Dr. Perera", "perera@sliit.lk", "Y2S2 2026",
                open, null, 70, 8, Arrays.asList(question2)));

        assertEquals("EC2943", session.getModuleCode());
        assertEquals("OOP", session.getModuleName());
        assertEquals(Arrays.asList(question1), session.getQuestionIds());
    }

    @Test
    void editWithUnknownQuestionLeavesSessionUnchanged() {
        FeedbackSession session = createSession(Arrays.asList(question1));
        LocalDateTime open = LocalDateTime.now().plusDays(2);

        assertThrows(QuestionNotFoundException.class, () -> sessions.edit(session.getId(), "EC2493",
                "Changed name", "Dr. Perera", "perera@sliit.lk", "Y2S2 2026",
                open, open.plusHours(5), 70, 8, Arrays.asList(999L)));

        assertEquals("EC2943", session.getModuleCode());
        assertEquals("OOP", session.getModuleName());
        assertEquals(Arrays.asList(question1), session.getQuestionIds());
    }

    @Test
    void editChangesDetailsAndSelectedQuestions() {
        FeedbackSession session = createSession(Arrays.asList(question1));
        LocalDateTime open = LocalDateTime.now().plusDays(2);
        LocalDateTime close = open.plusHours(5);

        FeedbackSession updated = sessions.edit(session.getId(), "EC2493", "New OOP name",
                "Dr. Perera", "perera@sliit.lk", "Y2S2 2026", open, close,
                70, 8, Arrays.asList(question2));

        assertEquals(session.getId(), updated.getId());
        assertEquals("EC2493", updated.getModuleCode());
        assertEquals("New OOP name", updated.getModuleName());
        assertEquals("Dr. Perera", updated.getLecturerName());
        assertEquals("perera@sliit.lk", updated.getLecturerEmail());
        assertEquals("Y2S2 2026", updated.getSemester());
        assertEquals(open, updated.getOpenAt());
        assertEquals(close, updated.getCloseAt());
        assertEquals(70, updated.getEnrolment());
        assertEquals(8, updated.getMinResponses());
        assertEquals(Arrays.asList(question2), updated.getQuestionIds());
        assertEquals(SessionStatus.SCHEDULED, updated.getStatus());
    }

    @Test
    void invalidEditDoesNotChangeTheSavedSession() {
        FeedbackSession session = createSession(Arrays.asList(question1));
        String oldModuleName = session.getModuleName();
        String oldEmail = session.getLecturerEmail();
        List<Long> oldQuestions = session.getQuestionIds();
        LocalDateTime open = LocalDateTime.now().plusDays(2);

        assertThrows(ValidationException.class, () -> sessions.edit(session.getId(), "EC2493",
                "Changed name", "Dr. Perera", "not-an-email", "Y2S2 2026",
                open, open.plusHours(5), 70, 8, Arrays.asList(question2)));

        assertEquals(oldModuleName, session.getModuleName());
        assertEquals(oldEmail, session.getLecturerEmail());
        assertEquals(oldQuestions, session.getQuestionIds());
    }

    @Test
    void inactiveQuestionIsRejectedWhenEditing() {
        FeedbackSession session = createSession(Arrays.asList(question1));
        questions.deactivate(question2);
        LocalDateTime open = LocalDateTime.now().plusDays(2);

        assertThrows(ValidationException.class, () -> sessions.edit(session.getId(), "EC2493",
                "Changed name", "Dr. Perera", "perera@sliit.lk", "Y2S2 2026",
                open, open.plusHours(5), 70, 8, Arrays.asList(question2)));

        assertEquals("EC2943", session.getModuleCode());
        assertEquals(Arrays.asList(question1), session.getQuestionIds());
    }

    @Test
    void openedSessionCannotBeEdited() {
        FeedbackSession session = createSession(Arrays.asList(question1));
        session.open();
        LocalDateTime open = LocalDateTime.now().plusDays(2);

        assertThrows(SessionStateException.class, () -> sessions.edit(session.getId(), "EC2493",
                "Changed name", "Dr. Perera", "perera@sliit.lk", "Y2S2 2026",
                open, open.plusHours(5), 70, 8, Arrays.asList(question2)));
    }

    @Test
    void editWithPastCloseTimeIsRejected() {
        FeedbackSession session = createSession(Arrays.asList(question1));
        LocalDateTime open = LocalDateTime.now().minusDays(2);
        LocalDateTime close = LocalDateTime.now().minusDays(1);

        assertThrows(ValidationException.class, () -> sessions.edit(session.getId(), "EC2493",
                "Changed name", "Dr. Perera", "perera@sliit.lk", "Y2S2 2026",
                open, close, 70, 8, Arrays.asList(question2)));
    }
}
