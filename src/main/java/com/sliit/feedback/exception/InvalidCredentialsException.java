package com.sliit.feedback.exception;

/** A generic login failure that does not reveal whether an email exists. */
public class InvalidCredentialsException extends RuntimeException {
    public InvalidCredentialsException() {
        super("Email or password is incorrect.");
    }
}
