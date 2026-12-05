package com.sliit.feedback.domain.question;

import com.sliit.feedback.exception.ValidationException;

/** A question where the student writes a free comment. */
public class TextQuestion extends Question {

    /**
     * Creates a free-text question.
     *
     * @param text question text
     * @param mandatory whether an answer is required
     */
    public TextQuestion(String text, boolean mandatory) {
        super(text, mandatory);
    }

    /** @return the type name used for free-text questions */
    @Override
    public String getType() {
        return "TEXT";
    }

    /** @return a short description of the text-answer limit */
    @Override
    public String getDetails() {
        return "Free text (max 1000 characters)";
    }

    /**
     * Checks that a required comment is present and no longer than 1,000 characters.
     *
     * @param answer answer text to check
     * @throws ValidationException when a required answer is missing or too long
     */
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
