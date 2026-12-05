package com.sliit.feedback.domain.session;

/** Life cycle of a feedback session: SCHEDULED -> OPEN -> CLOSED. */
public enum SessionStatus {
    /** The session is waiting for its opening time. */
    SCHEDULED,
    /** The session is accepting feedback. */
    OPEN,
    /** The session no longer accepts feedback. */
    CLOSED
}
