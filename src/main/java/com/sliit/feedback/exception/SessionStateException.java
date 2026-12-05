package com.sliit.feedback.exception;

/** Thrown when an action is not allowed in the session's current state (e.g. closing a session that never opened). */
public class SessionStateException extends RuntimeException {

    /**
     * Creates an error describing an operation that the current session state forbids.
     *
     * @param message explanation of why the operation is not allowed
     */
    public SessionStateException(String message) {
        super(message);
    }
}
