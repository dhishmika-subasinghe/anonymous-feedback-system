package com.sliit.feedback.exception;

/** Thrown when sending a report email fails. */
public class EmailDeliveryException extends RuntimeException {

    /**
     * Creates an error and keeps the original delivery failure for diagnosis.
     *
     * @param message safe explanation of the delivery failure
     * @param cause   original failure
     */
    public EmailDeliveryException(String message, Throwable cause) {
        super(message, cause);
    }
}
