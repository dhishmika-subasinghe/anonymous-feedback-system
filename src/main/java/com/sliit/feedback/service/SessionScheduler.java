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
import java.util.List;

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

    public SessionScheduler(SessionRepository repository) {
        this.repository = repository;
    }

    /** Other classes (for example the analysis service) register here to hear about closed sessions. */
    public synchronized void addListener(SessionClosedListener listener) {
        listeners.add(listener);
    }

    /** Spring calls this method automatically every 60 seconds. */
    @Scheduled(fixedRate = 60000)
    public void run() {
        updateStatuses(LocalDateTime.now());
    }

    /**
     * Opens the sessions whose open time has come and closes the sessions whose
     * close time has come. The time is a parameter so we can test it with any time.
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
            }
        }
    }

    /**
     * Closes an open session right now.
     * Throws SessionNotFoundException if the id is wrong, and SessionStateException
     * if the session is not open.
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

        // tell every listener
        for (SessionClosedListener listener : listeners) {
            try {
                listener.onSessionClosed(session);
            } catch (RuntimeException e) {
                // one broken listener must not stop the others
                log.error("A listener failed for session " + session.getId() + ": " + e.getMessage());
            }
        }
    }
}
