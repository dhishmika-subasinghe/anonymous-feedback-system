package com.sliit.feedback.exception;

/** Thrown when feedback is submitted after its session has closed. */
public class SessionClosedException extends RuntimeException {

    /** Creates a clear error for a closed feedback session. */
    public SessionClosedException() {
        super("This feedback session is closed.");
    }
}
