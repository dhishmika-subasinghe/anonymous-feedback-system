package com.sliit.feedback.exception;

/** Thrown when a question with the given id does not exist. */
public class QuestionNotFoundException extends RuntimeException {

    public QuestionNotFoundException(long id) {
        super("Question not found: " + id);
    }
}
