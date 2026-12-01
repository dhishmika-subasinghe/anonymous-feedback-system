package com.sliit.feedback.domain.question;

import com.sliit.feedback.exception.ValidationException;

/** A free-text comment question. */
public class TextQuestion extends Question {

    public static final int MAX_LENGTH = 1000;

    public TextQuestion(String text, boolean mandatory) {
        super(text, mandatory);
    }

    @Override
    public String getType() {
        return "TEXT";
    }

    @Override
    public String getDetails() {
        return "Free text (max " + MAX_LENGTH + " characters)";
    }

    @Override
    public void validateAnswer(String answer) {
        if (isEmptyOptional(answer)) {
            return;
        }
        if (answer.length() > MAX_LENGTH) {
            throw new ValidationException("Comment must be at most " + MAX_LENGTH + " characters");
        }
    }
}
