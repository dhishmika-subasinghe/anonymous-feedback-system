package com.sliit.feedback.exception;

/** Thrown when a feedback session with the given id does not exist. */
public class SessionNotFoundException extends RuntimeException {

    public SessionNotFoundException(long id) {
        super("Session not found: " + id);
    }
}
