package com.sliit.feedback.exception;

/** Thrown when an action is not allowed in the session's current state (e.g. closing a session that never opened). */
public class SessionStateException extends RuntimeException {

    public SessionStateException(String message) {
        super(message);
    }
}
