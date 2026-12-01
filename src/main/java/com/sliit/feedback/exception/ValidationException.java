package com.sliit.feedback.exception;

/** Thrown when user input or an object's data is not valid (empty text, rating out of range ...). */
public class ValidationException extends RuntimeException {

    public ValidationException(String message) {
        super(message);
    }
}
