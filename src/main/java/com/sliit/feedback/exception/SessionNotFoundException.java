package com.sliit.feedback.exception;

/** Thrown when a feedback session with the given id does not exist. */
public class SessionNotFoundException extends RuntimeException {

    /**
     * Creates an error for a session id that was not found.
     *
     * @param id id that could not be found
     */
    public SessionNotFoundException(long id) {
        super("Session not found: " + id);
    }
}
