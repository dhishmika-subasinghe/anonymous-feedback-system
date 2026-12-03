package com.sliit.feedback.domain.question;

import com.sliit.feedback.exception.ValidationException;

/** A question where the student writes a free comment. */
public class TextQuestion extends Question {

    public TextQuestion(String text, boolean mandatory) {
        super(text, mandatory);
    }

    @Override
    public String getType() {
        return "TEXT";
    }

    @Override
    public String getDetails() {
        return "Free text (max 1000 characters)";
    }

    @Override
    public void validateAnswer(String answer) {
        if (answer == null || answer.trim().isEmpty()) {
            if (isMandatory()) {
                throw new ValidationException("This question is required");
            }
            return;
        }

        if (answer.length() > 1000) {
            throw new ValidationException("Comment must be at most 1000 characters");
        }
    }
}
