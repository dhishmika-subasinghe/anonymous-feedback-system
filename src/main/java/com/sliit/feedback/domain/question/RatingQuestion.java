package com.sliit.feedback.domain.question;

import com.sliit.feedback.exception.ValidationException;

/** A question answered with a whole number from 1 to 5. */
public class RatingQuestion extends Question {

    public static final int MIN = 1;
    public static final int MAX = 5;

    public RatingQuestion(String text, boolean mandatory) {
        super(text, mandatory);
    }

    @Override
    public String getType() {
        return "RATING";
    }

    @Override
    public String getDetails() {
        return "Rating " + MIN + " to " + MAX;
    }

    @Override
    public void validateAnswer(String answer) {
        if (isEmptyOptional(answer)) {
            return;
        }
        int value;
        try {
            value = Integer.parseInt(answer.trim());
        } catch (NumberFormatException e) {
            throw new ValidationException("Rating must be a whole number from " + MIN + " to " + MAX);
        }
        if (value < MIN || value > MAX) {
            throw new ValidationException("Rating must be between " + MIN + " and " + MAX);
        }
    }
}
