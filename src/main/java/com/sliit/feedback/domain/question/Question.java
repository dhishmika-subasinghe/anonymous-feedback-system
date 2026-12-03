package com.sliit.feedback.domain.question;

import com.sliit.feedback.exception.ValidationException;

/**
 * Parent class of all questions on the feedback form.
 * It is abstract, so we can never write "new Question(...)".
 * We only create its children: RatingQuestion, MultipleChoiceQuestion, TextQuestion.
 *
 * OOP used here:
 *  - Encapsulation: the fields are private, we use getters and setters.
 *  - Abstraction: the three abstract methods have no body, every child writes its own.
 */
public abstract class Question {

    private long id;            // 0 means "not saved yet"
    private String text;        // the question itself
    private boolean mandatory;  // true = the student must answer
    private boolean active;     // false = hidden from new sessions

    public Question(String text, boolean mandatory) {
        setText(text);          // uses the setter so the text is checked
        this.mandatory = mandatory;
        this.active = true;
    }

    // each child class must write these three methods (polymorphism)
    public abstract String getType();

    public abstract String getDetails();

    public abstract void validateAnswer(String answer);

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getText() {
        return text;
    }

    /** Setter with a check: the text cannot be empty or too long. */
    public void setText(String text) {
        if (text == null || text.trim().isEmpty()) {
            throw new ValidationException("Question text must not be empty");
        }
        if (text.trim().length() > 300) {
            throw new ValidationException("Question text must be at most 300 characters");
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

    /** We never delete a question (old reports need it). We only hide it. */
    public void deactivate() {
        this.active = false;
    }
}
