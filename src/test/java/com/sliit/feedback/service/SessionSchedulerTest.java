package com.sliit.feedback.service;

import com.sliit.feedback.domain.session.FeedbackSession;
import com.sliit.feedback.domain.session.SessionStatus;
import com.sliit.feedback.exception.SessionNotFoundException;
import com.sliit.feedback.exception.SessionStateException;
import com.sliit.feedback.observer.SessionClosedListener;
import com.sliit.feedback.repository.memory.InMemorySessionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SessionSchedulerTest {

    private static final LocalDateTime OPEN = LocalDateTime.of(2026, 12, 6, 9, 0);
    private static final LocalDateTime CLOSE = LocalDateTime.of(2026, 12, 6, 17, 0);

    // a listener that only counts how many times it was called
    private static class CountingListener implements SessionClosedListener {
        int count = 0;

        @Override
        public void onSessionClosed(FeedbackSession session) {
            count++;
        }
    }

    // a listener that always fails
    private static class BrokenListener implements SessionClosedListener {
        @Override
        public void onSessionClosed(FeedbackSession session) {
            throw new IllegalStateException("broken listener");
        }
    }

    private static class RecoveringListener implements SessionClosedListener {
        int attempts = 0;
        int successes = 0;

        @Override
        public void onSessionClosed(FeedbackSession session) {
            attempts++;
            if (attempts == 1) throw new IllegalStateException("temporary failure");
            successes++;
        }
    }

    private InMemorySessionRepository repository;
    private SessionScheduler scheduler;
    private CountingListener counter;
    private long sessionId;

    @BeforeEach
    void setUp() {
        repository = new InMemorySessionRepository();
        scheduler = new SessionScheduler(repository);
        counter = new CountingListener();
        scheduler.addListener(counter);

        FeedbackSession session = new FeedbackSession("EC2943", "OOP", "Dr. Silva", "silva@sliit.lk",
                "Y2S1 2026", OPEN, CLOSE, 60, 5);
        session.assignQuestions(Arrays.asList(1L));
        sessionId = repository.save(session).getId();
    }

    private SessionStatus currentStatus() {
        return repository.findById(sessionId).getStatus();
    }

    @Test
    void staysScheduledBeforeOpenTime() {
        scheduler.updateStatuses(OPEN.minusMinutes(1));
        assertEquals(SessionStatus.SCHEDULED, currentStatus());
    }

    @Test
    void opensWhenOpenTimeIsReached() {
        scheduler.updateStatuses(OPEN);
        assertEquals(SessionStatus.OPEN, currentStatus());
        assertEquals(0, counter.count);
    }

    @Test
    void closesAtCloseTimeAndNotifiesOnlyOnce() {
        scheduler.updateStatuses(OPEN);
        scheduler.updateStatuses(CLOSE);
        scheduler.updateStatuses(CLOSE.plusMinutes(1));   // second run: must not notify again
        assertEquals(SessionStatus.CLOSED, currentStatus());
        assertEquals(1, counter.count);
    }

    @Test
    void sessionThatEndedWhileTheProgramWasOffOpensAndClosesInOneRun() {
        scheduler.updateStatuses(CLOSE.plusHours(2));
        assertEquals(SessionStatus.CLOSED, currentStatus());
        assertEquals(1, counter.count);
    }

    @Test
    void manualCloseClosesAndNotifies() {
        scheduler.updateStatuses(OPEN);
        scheduler.closeManually(sessionId);
        assertEquals(SessionStatus.CLOSED, currentStatus());
        assertEquals(1, counter.count);
    }

    @Test
    void manualCloseOfScheduledSessionFails() {
        assertThrows(SessionStateException.class, () -> scheduler.closeManually(sessionId));
        assertEquals(0, counter.count);
    }

    @Test
    void manualCloseOfClosedSessionFailsWithoutNotifyingAgain() {
        scheduler.updateStatuses(OPEN);
        scheduler.updateStatuses(CLOSE);

        assertThrows(SessionStateException.class, () -> scheduler.closeManually(sessionId));

        assertEquals(SessionStatus.CLOSED, currentStatus());
        assertEquals(1, counter.count);
    }

    @Test
    void manualCloseOfUnknownSessionFails() {
        assertThrows(SessionNotFoundException.class, () -> scheduler.closeManually(99));
    }

    @Test
    void brokenListenerDoesNotStopTheOthers() {
        CountingListener second = new CountingListener();
        scheduler.addListener(new BrokenListener());
        scheduler.addListener(second);

        scheduler.updateStatuses(OPEN);
        scheduler.closeManually(sessionId);

        assertEquals(1, counter.count);   // the listener before the broken one
        assertEquals(1, second.count);    // the listener after the broken one
        assertEquals(SessionStatus.CLOSED, currentStatus());
    }

    @Test
    void retriesFailedListenerAndDoesNotRepeatSuccessfulNotifications() {
        RecoveringListener recovering = new RecoveringListener();
        scheduler.addListener(recovering);

        scheduler.updateStatuses(OPEN);
        scheduler.updateStatuses(CLOSE); // first listener attempt fails
        scheduler.updateStatuses(CLOSE.plusMinutes(1)); // closed session retries
        scheduler.updateStatuses(CLOSE.plusMinutes(2)); // successful listener is not repeated

        assertEquals(2, recovering.attempts);
        assertEquals(1, recovering.successes);
    }

    @Test
    void closedSessionsAreReprocessedAfterSchedulerRestart() {
        scheduler.updateStatuses(OPEN);
        scheduler.updateStatuses(CLOSE);

        SessionScheduler restartedScheduler = new SessionScheduler(repository);
        CountingListener recoveredListener = new CountingListener();
        restartedScheduler.addListener(recoveredListener);
        restartedScheduler.updateStatuses(CLOSE.plusMinutes(1));

        assertEquals(1, recoveredListener.count);
        assertEquals(SessionStatus.CLOSED, currentStatus());
    }
}
