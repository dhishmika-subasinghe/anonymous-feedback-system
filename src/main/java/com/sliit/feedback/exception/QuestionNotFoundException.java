package com.sliit.feedback.exception;

/** Thrown when a question with the given id does not exist. */
public class QuestionNotFoundException extends RuntimeException {

    /**
     * Creates an error for a question id that was not found.
     *
     * @param id id that could not be found
     */
    public QuestionNotFoundException(long id) {
        super("Question not found: " + id);
    }
}
