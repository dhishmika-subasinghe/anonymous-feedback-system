package com.sliit.feedback.domain.response;

import com.sliit.feedback.exception.ValidationException;

/** One answer to one question, stored without any student or access-code details. */
public final class Answer {

    private static final int MAX_LENGTH = 1000;

    private final String questionId;
    private final String answerValue;

    /**
     * Creates an immutable answer.
     *
     * @param questionId id of the question that was answered
     * @param answerValue answer text; an empty string is allowed for an optional question
     */
    public Answer(String questionId, String answerValue) {
        if (questionId == null || questionId.isBlank()) {
            throw new ValidationException("Invalid question ID");
        }
        if (answerValue == null) {
            throw new ValidationException("Answer cannot be null");
        }
        if (answerValue.trim().length() > MAX_LENGTH) {
            throw new ValidationException("Answer must contain no more than 1000 characters");
        }
        this.questionId = questionId.trim();
        this.answerValue = answerValue.trim();
    }

    /** Returns the question id for this answer.
     * @return question id
     */
    public String getQuestionId() {
        return questionId;
    }

    /** Returns the answer text.
     * @return answer value
     */
    public String getAnswerValue() {
        return answerValue;
    }
}
