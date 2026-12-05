package com.sliit.feedback.exception;

/** Thrown when user input or an object's data is not valid (empty text, rating out of range ...). */
public class ValidationException extends RuntimeException {

    /**
     * Creates an input-validation error with a message for the user.
     *
     * @param message explanation of the invalid value
     */
    public ValidationException(String message) {
        super(message);
    }
}
