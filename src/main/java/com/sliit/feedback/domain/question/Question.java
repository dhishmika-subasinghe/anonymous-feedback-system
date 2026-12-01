package com.sliit.feedback.domain.question;

import com.sliit.feedback.exception.ValidationException;

/**
 * A question on the feedback form. This is the parent class: every question has
 * text, a mandatory flag and an active flag. Each question TYPE (rating, multiple
 * choice, free text) decides for itself what a valid answer looks like.
 */
public abstract class Question {

    private static final int MAX_TEXT_LENGTH = 300;

    private long id;                 // 0 = not saved yet
    private String text;
    private boolean mandatory;
    private boolean active = true;   // deactivated questions are hidden from new sessions

    /**
     * @param text      the question text (must not be empty)
     * @param mandatory true if the student must answer it
     */
    protected Question(String text, boolean mandatory) {
        setText(text);
        this.mandatory = mandatory;
    }

    /** @return the type name shown in the admin page, e.g. RATING */
    public abstract String getType();

    /** @return a short description of the answer format, shown in the admin page */
    public abstract String getDetails();

    /**
     * Checks a student's answer. Every subclass has its own rule (polymorphism).
     *
     * @param answer the raw answer from the form (may be null or empty for optional questions)
     * @throws ValidationException if the answer is not acceptable
     */
    public abstract void validateAnswer(String answer);

    /**
     * Shared helper for subclasses.
     *
     * @return true if the answer is empty AND the question is optional (nothing more to check)
     * @throws ValidationException if the answer is empty but the question is mandatory
     */
    protected boolean isEmptyOptional(String answer) {
        if (answer == null || answer.isBlank()) {
            if (mandatory) {
                throw new ValidationException("This question is required");
            }
            return true;
        }
        return false;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getText() {
        return text;
    }

    /** Validated setter: text cannot be empty or longer than 300 characters. */
    public void setText(String text) {
        if (text == null || text.isBlank()) {
            throw new ValidationException("Question text must not be empty");
        }
        if (text.trim().length() > MAX_TEXT_LENGTH) {
            throw new ValidationException("Question text must be at most " + MAX_TEXT_LENGTH + " characters");
        }
        this.text = text.trim();
    }

    public boolean isMandatory() {
        return mandatory;
    }

    public void setMandatory(boolean mandatory) {
        this.mandatory = mandatory;
    }

    public boolean isActive() {
        return active;
    }

    /** Hides the question from future sessions (we never delete, old reports still need it). */
    public void deactivate() {
        this.active = false;
    }
}
