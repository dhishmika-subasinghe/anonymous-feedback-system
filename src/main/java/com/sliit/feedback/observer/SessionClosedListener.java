package com.sliit.feedback.observer;

import com.sliit.feedback.domain.session.FeedbackSession;

/**
 * Observer pattern: any class that wants to react when a session closes
 * (for example the analysis service) implements this interface and registers
 * itself with the SessionScheduler.
 */
public interface SessionClosedListener {

    /** Called once, right after a session changes to CLOSED. */
    void onSessionClosed(FeedbackSession session);
}
