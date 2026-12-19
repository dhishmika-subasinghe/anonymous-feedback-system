package com.sliit.feedback.service;

import com.sliit.feedback.domain.session.FeedbackSession;
import com.sliit.feedback.domain.session.SessionStatus;
import com.sliit.feedback.exception.SessionNotFoundException;
import com.sliit.feedback.observer.SessionClosedListener;
import com.sliit.feedback.repository.SessionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Opens and closes sessions at the right time (FR7), closes a session
 * manually when the admin clicks the button (FR9), and tells the listeners
 * when a session has closed (Observer pattern).
 */
@Component
public class SessionScheduler {

    private static final Logger log = LoggerFactory.getLogger(SessionScheduler.class);

    private final SessionRepository repository;
    private final List<SessionClosedListener> listeners = new ArrayList<>();
    // A listener is marked complete only after it returns successfully. Closed
    // sessions are revisited on every scheduler pass, which also recovers work
    // after an application restart because this set is intentionally in memory.
    private final Map<Long, Set<SessionClosedListener>> completedNotifications = new java.util.HashMap<>();

    /**
     * Creates the scheduler with the repository containing the sessions to check.
     *
     * @param repository session storage
     */
    public SessionScheduler(SessionRepository repository) {
        this.repository = repository;
    }

    /**
     * Registers a listener to be told when a session closes.
     *
     * @param listener object that should receive close notifications
     */
    public synchronized void addListener(SessionClosedListener listener) {
        listeners.add(listener);
    }

    /** Checks session times; Spring calls this method every 60 seconds. */
    @Scheduled(fixedRate = 60000)
    public void run() {
        updateStatuses(LocalDateTime.now());
    }

    /**
     * Opens the sessions whose open time has come and closes the sessions whose
     * close time has come. The time is a parameter so we can test it with any time.
     *
     * @param now time used to decide which sessions should open or close
     */
    public synchronized void updateStatuses(LocalDateTime now) {
        for (FeedbackSession session : repository.findAll()) {

            // time to open?
            if (session.getStatus() == SessionStatus.SCHEDULED && !now.isBefore(session.getOpenAt())) {
                session.open();
                repository.save(session);
                log.info("Session " + session.getId() + " (" + session.getModuleCode() + ") opened");
            }

            // time to close?
            if (session.getStatus() == SessionStatus.OPEN && !now.isBefore(session.getCloseAt())) {
                closeAndNotify(session);
            } else if (session.getStatus() == SessionStatus.CLOSED) {
                notifyListeners(session);
            }
        }
    }

    /**
     * Closes an open session right now.
     * Throws SessionNotFoundException if the id is wrong, and SessionStateException
     * if the session is not open.
     *
     * @param id id of the session to close
     * @return the closed session
     * @throws SessionNotFoundException when the id does not exist
     * @throws com.sliit.feedback.exception.SessionStateException when the session is not open
     */
    public synchronized FeedbackSession closeManually(long id) {
        FeedbackSession session = repository.findById(id);
        if (session == null) {
            throw new SessionNotFoundException(id);
        }
        closeAndNotify(session);
        return session;
    }

    private void closeAndNotify(FeedbackSession session) {
        session.close();
        repository.save(session);
        log.info("Session " + session.getId() + " (" + session.getModuleCode() + ") closed");

        notifyListeners(session);
    }

    private void notifyListeners(FeedbackSession session) {
        Set<SessionClosedListener> completed = completedNotifications.computeIfAbsent(
                session.getId(), ignored -> Collections.newSetFromMap(new IdentityHashMap<>()));
        for (SessionClosedListener listener : listeners) {
            if (completed.contains(listener)) continue;
            try {
                listener.onSessionClosed(session);
                completed.add(listener);
            } catch (RuntimeException e) {
                // Keep it pending so the next scheduled pass can retry it.
                log.error("A listener failed for session {} and will be retried: {}",
                        session.getId(), e.getMessage());
            }
        }
    }
}
