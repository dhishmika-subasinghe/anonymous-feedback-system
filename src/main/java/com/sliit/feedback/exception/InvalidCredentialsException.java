package com.sliit.feedback.exception;

/** A generic login failure that does not reveal whether an email exists. */
public class InvalidCredentialsException extends RuntimeException {
    /** Creates the generic login failure message. */
    public InvalidCredentialsException() {
        super("Email or password is incorrect.");
    }
}
