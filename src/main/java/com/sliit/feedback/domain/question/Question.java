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
    private String section;      // group used to calculate report section scores
    private boolean mandatory;  // true = the student must answer
    private boolean active;     // false = hidden from new sessions

    /**
     * Creates an active question and checks its text.
     *
     * @param text the question shown on the feedback form
     * @param mandatory whether an answer is required
     * @throws ValidationException when the text is empty or too long
     */
    public Question(String text, boolean mandatory) {
        this(text, mandatory, "GENERAL");
    }

    /** Creates an active question with a report section.
     *
     * @param text the question shown on the feedback form
     * @param mandatory whether an answer is required
     * @param section label used to group the question in report scores
     * @throws ValidationException when the text or section is invalid
     */
    public Question(String text, boolean mandatory, String section) {
        setText(text);          // uses the setter so the text is checked
        setSection(section);
        this.mandatory = mandatory;
        this.active = true;
    }

    // Each child class supplies its own type, details and answer rules.
    /**
     * Gives the type name that is displayed for this question.
     *
     * @return the name of this question type
     */
    public abstract String getType();

    /**
     * Gives details that are specific to this question type.
     *
     * @return details to show about this question type
     */
    public abstract String getDetails();

    /**
     * Checks the answer using the rules for this question type.
     *
     * @param answer answer text to check
     * @throws ValidationException when the answer does not follow this type's rules
     */
    public abstract void validateAnswer(String answer);

    /**
     * Gets the id assigned when this question is saved.
     *
     * @return the saved question id
     */
    public long getId() {
        return id;
    }

    /**
     * Sets the id assigned by the repository.
     *
     * @param id saved question id
     */
    public void setId(long id) {
        this.id = id;
    }

    /**
     * Gets the text displayed on the feedback form.
     *
     * @return the question text
     */
    public String getText() {
        return text;
    }

    /**
     * Changes the question text after checking its length and content.
     *
     * @param text the new text
     * @throws ValidationException when the text is empty or longer than 300 characters
     */
    public void setText(String text) {
        if (text == null || text.trim().isEmpty()) {
            throw new ValidationException("Question text must not be empty");
        }
        if (text.trim().length() > 300) {
            throw new ValidationException("Question text must be at most 300 characters");
        }
        this.text = text.trim();
    }

    /** Gets the section used to group this question in report scores.
     * @return the report section label
     */
    public String getSection() { return section; }

    /** Sets a short non-empty section label such as LECTURER or MODULE.
     * @param section the new report section label
     * @throws ValidationException when the label is empty or too long
     */
    public void setSection(String section) {
        if (section == null || section.trim().isEmpty() || section.trim().length() > 50) {
            throw new ValidationException("Question section must contain 1 to 50 characters");
        }
        this.section = section.trim().toUpperCase(java.util.Locale.ROOT);
    }

    /**
     * Checks whether students must answer this question.
     *
     * @return true when an answer is required
     */
    public boolean isMandatory() {
        return mandatory;
    }

    /**
     * Sets whether an answer is required.
     *
     * @param mandatory true when an answer is required
     */
    public void setMandatory(boolean mandatory) {
        this.mandatory = mandatory;
    }

    /**
     * Checks whether this question is available for new sessions.
     *
     * @return true when the question is active
     */
    public boolean isActive() {
        return active;
    }

    /** Hides this question from new sessions without deleting its history. */
    public void deactivate() {
        this.active = false;
    }
}
