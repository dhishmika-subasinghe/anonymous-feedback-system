package com.sliit.feedback.domain.response;

import com.sliit.feedback.exception.ValidationException;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * An anonymous submission for one feedback session.
 *
 * <p>It stores the session, calendar date, and answers only. It deliberately has
 * no student id, access-code id, network address, or exact submission time.</p>
 */
public final class Response {

    private final long sessionId;
    private final LocalDate submittedDate;
    private final List<Answer> answers;

    /**
     * Creates an immutable anonymous response.
     *
     * @param sessionId feedback session receiving this response
     * @param submittedDate calendar date of submission, without time of day
     * @param answers answers included in the submission
     */
    public Response(long sessionId, LocalDate submittedDate, List<Answer> answers) {
        if (sessionId < 1) {
            throw new ValidationException("Session id must be positive");
        }
        if (submittedDate == null) {
            throw new ValidationException("Submission date is required");
        }
        if (answers == null || answers.isEmpty()) {
            throw new ValidationException("A response must contain at least one answer");
        }

        List<Answer> safeAnswers = new ArrayList<>();
        Set<String> questionIds = new HashSet<>();
        for (Answer answer : answers) {
            if (answer == null) {
                throw new ValidationException("A response cannot contain a missing answer");
            }
            if (!questionIds.add(answer.getQuestionId())) {
                throw new ValidationException("A response cannot answer the same question twice");
            }
            safeAnswers.add(answer);
        }

        this.sessionId = sessionId;
        this.submittedDate = submittedDate;
        this.answers = List.copyOf(safeAnswers);
    }

    /** Returns the feedback session id.
     * @return session id
     */
    public long getSessionId() {
        return sessionId;
    }

    /** Returns the submission calendar date without an exact time.
     * @return submission date
     */
    public LocalDate getSubmittedDate() {
        return submittedDate;
    }

    /** Returns an unmodifiable list of answers.
     * @return answers in this response
     */
    public List<Answer> getAnswers() {
        return answers;
    }
}
