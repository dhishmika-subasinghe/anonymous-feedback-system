package com.sliit.feedback.exception;

/** Thrown when an access code is unknown, expired, or otherwise invalid. */
public class InvalidAccessCodeException extends RuntimeException {

    /** Creates a generic error that does not reveal or repeat the submitted code. */
    public InvalidAccessCodeException() {
        super("The access code is invalid or expired.");
    }
}
