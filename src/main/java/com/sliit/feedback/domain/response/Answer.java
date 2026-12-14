package com.sliit.feedback.domain.response;

import com.sliit.feedback.exception.ValidationException;

/** One answer to one question, stored without any student or access-code details. */
public final class Answer {

    private final long questionId;
    private final String text;

    /**
     * Creates an immutable answer.
     *
     * @param questionId id of the question that was answered
     * @param text answer text; an empty string is allowed for an optional question
     */
    public Answer(long questionId, String text) {
        if (questionId < 1) {
            throw new ValidationException("Question id must be positive");
        }
        if (text == null || text.trim().length() > 1000) {
            throw new ValidationException("Answer must contain no more than 1000 characters");
        }
        this.questionId = questionId;
        this.text = text.trim();
    }

    /** Returns the question id for this answer.
     * @return question id
     */
    public long getQuestionId() {
        return questionId;
    }

    /** Returns the answer text.
     * @return answer text
     */
    public String getText() {
        return text;
    }
}
