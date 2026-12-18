package com.sliit.feedback.exception;

/** Thrown when an already-used access code is used to submit feedback again. */
public class DuplicateSubmissionException extends RuntimeException {

    /** Creates an error without including the access code or student identity. */
    public DuplicateSubmissionException() {
        super("This access code has already been used.");
    }
}
