package com.sliit.feedback.observer;

import com.sliit.feedback.domain.session.FeedbackSession;

/**
 * Observer pattern: any class that wants to react when a session closes
 * (for example the analysis service) implements this interface and registers
 * itself with the SessionScheduler.
 */
@FunctionalInterface
public interface SessionClosedListener {

    /**
     * Called after a session changes to CLOSED.
     *
     * @param session session that has just closed
     */
    void onSessionClosed(FeedbackSession session);
}
