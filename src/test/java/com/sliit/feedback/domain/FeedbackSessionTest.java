package com.sliit.feedback.domain;

import com.sliit.feedback.domain.session.FeedbackSession;
import com.sliit.feedback.domain.session.SessionStatus;
import com.sliit.feedback.exception.SessionStateException;
import com.sliit.feedback.exception.ValidationException;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class FeedbackSessionTest {

    private static final LocalDateTime OPEN = LocalDateTime.of(2026, 12, 6, 9, 0);
    private static final LocalDateTime CLOSE = LocalDateTime.of(2026, 12, 6, 17, 0);

    // makes a session, the values we want to test can be changed
    private FeedbackSession makeSession(String email, LocalDateTime open, LocalDateTime close,
                                        int enrolment, int minResponses) {
        return new FeedbackSession("ec2943", "OOP", "Dr. Silva", email, "Y2S1 2026",
                open, close, enrolment, minResponses);
    }

    private FeedbackSession validSession() {
        return makeSession("silva@sliit.lk", OPEN, CLOSE, 60, 5);
    }

    @Test
    void newSessionIsScheduledAndModuleCodeIsUpperCase() {
        FeedbackSession session = validSession();
        assertEquals(SessionStatus.SCHEDULED, session.getStatus());
        assertEquals("EC2943", session.getModuleCode());
    }

    @Test
    void closeTimeMustBeAfterOpenTime() {
        assertThrows(ValidationException.class, () -> makeSession("a@b.lk", CLOSE, OPEN, 60, 5));
        assertThrows(ValidationException.class, () -> makeSession("a@b.lk", OPEN, OPEN, 60, 5));
    }

    @Test
    void wrongNumbersAreRejected() {
        assertThrows(ValidationException.class, () -> makeSession("a@b.lk", OPEN, CLOSE, 0, 1));
        assertThrows(ValidationException.class, () -> makeSession("a@b.lk", OPEN, CLOSE, 60, 0));
        assertThrows(ValidationException.class, () -> makeSession("a@b.lk", OPEN, CLOSE, 10, 11));
    }

    @Test
    void wrongEmailIsRejected() {
        assertThrows(ValidationException.class, () -> makeSession("not-an-email", OPEN, CLOSE, 60, 5));
    }

    @Test
    void statusMustFollowTheOrder() {
        FeedbackSession session = validSession();

        // cannot close before it is open
        assertThrows(SessionStateException.class, () -> session.close());

        session.open();
        assertEquals(SessionStatus.OPEN, session.getStatus());

        // cannot open twice
        assertThrows(SessionStateException.class, () -> session.open());

        session.close();
        assertEquals(SessionStatus.CLOSED, session.getStatus());

        // cannot close twice
        assertThrows(SessionStateException.class, () -> session.close());
    }

    @Test
    void questionsCanOnlyBeAssignedBeforeOpening() {
        FeedbackSession session = validSession();

        assertThrows(ValidationException.class, () -> session.assignQuestions(new ArrayList<Long>()));

        session.assignQuestions(Arrays.asList(1L, 2L));
        assertEquals(2, session.getQuestionCount());

        session.open();
        assertThrows(SessionStateException.class, () -> session.assignQuestions(Arrays.asList(3L)));
    }

    @Test
    void scheduledDetailsCanBeUpdatedAndKeepIdAndQuestions() {
        FeedbackSession session = validSession();
        session.setId(12);
        session.assignQuestions(Arrays.asList(1L, 2L));

        session.updateDetails("ec2493", "New OOP name", "Dr. Perera", "perera@sliit.lk",
                "Y2S2 2026", OPEN.plusDays(1), CLOSE.plusDays(1), 70, 8);

        assertEquals(12, session.getId());
        assertEquals("EC2493", session.getModuleCode());
        assertEquals("New OOP name", session.getModuleName());
        assertEquals("Dr. Perera", session.getLecturerName());
        assertEquals("perera@sliit.lk", session.getLecturerEmail());
        assertEquals("Y2S2 2026", session.getSemester());
        assertEquals(OPEN.plusDays(1), session.getOpenAt());
        assertEquals(CLOSE.plusDays(1), session.getCloseAt());
        assertEquals(70, session.getEnrolment());
        assertEquals(8, session.getMinResponses());
        assertEquals(Arrays.asList(1L, 2L), session.getQuestionIds());
        assertEquals(SessionStatus.SCHEDULED, session.getStatus());
    }

    @Test
    void detailsCannotBeUpdatedAfterSessionOpens() {
        FeedbackSession session = validSession();
        session.open();

        assertThrows(SessionStateException.class, () -> session.updateDetails(
                "EC2493", "New OOP name", "Dr. Perera", "perera@sliit.lk",
                "Y2S2 2026", OPEN.plusDays(1), CLOSE.plusDays(1), 70, 8));
    }

    @Test
    void invalidDetailsDoNotPartiallyChangeSession() {
        FeedbackSession session = validSession();

        assertThrows(ValidationException.class, () -> session.updateDetails(
                "EC2493", "New OOP name", "Dr. Perera", "not-an-email",
                "Y2S2 2026", OPEN.plusDays(1), CLOSE.plusDays(1), 70, 8));

        assertEquals("EC2943", session.getModuleCode());
        assertEquals("OOP", session.getModuleName());
        assertEquals("silva@sliit.lk", session.getLecturerEmail());
        assertEquals(60, session.getEnrolment());
    }
}
