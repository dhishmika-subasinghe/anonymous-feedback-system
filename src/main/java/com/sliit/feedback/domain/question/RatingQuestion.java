package com.sliit.feedback.domain.question;

import com.sliit.feedback.exception.ValidationException;

/** A question that is answered with a number from 1 to 5. Child of Question (inheritance). */
public class RatingQuestion extends Question {

    /**
     * Creates a rating question whose answers must be from 1 to 5.
     *
     * @param text question text
     * @param mandatory whether an answer is required
     */
    public RatingQuestion(String text, boolean mandatory) {
        super(text, mandatory);   // the parent constructor does the common work
    }

    /** @return the type name used for rating questions */
    @Override
    public String getType() {
        return "RATING";
    }

    /** @return a short description of the allowed rating range */
    @Override
    public String getDetails() {
        return "Rating 1 to 5";
    }

    /**
     * Checks that a required answer is a whole number from 1 to 5.
     *
     * @param answer answer text to check
     * @throws ValidationException when a required answer is missing or not from 1 to 5
     */
    @Override
    public void validateAnswer(String answer) {
        // empty answer: fine if the question is optional, error if it is mandatory
        if (answer == null || answer.trim().isEmpty()) {
            if (isMandatory()) {
                throw new ValidationException("This question is required");
            }
            return;
        }

        // the answer must be a whole number
        int value;
        try {
            value = Integer.parseInt(answer.trim());
        } catch (NumberFormatException e) {
            throw new ValidationException("Rating must be a whole number from 1 to 5");
        }

        // and it must be between 1 and 5
        if (value < 1 || value > 5) {
            throw new ValidationException("Rating must be between 1 and 5");
        }
    }
}
