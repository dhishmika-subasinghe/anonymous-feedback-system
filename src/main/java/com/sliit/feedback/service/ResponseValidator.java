package com.sliit.feedback.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.stereotype.Service;

import com.sliit.feedback.domain.question.Question;
import com.sliit.feedback.domain.response.Answer;
import com.sliit.feedback.domain.session.FeedbackSession;
import com.sliit.feedback.domain.session.SessionStatus;
import com.sliit.feedback.exception.SessionClosedException;
import com.sliit.feedback.exception.ValidationException;

/** Checks that a submitted answer map matches a session's selected questions and rules. */
@Service
public class ResponseValidator {
    private final QuestionService questions;

    /** Creates the validator with question lookup.
     * @param questions service that loads questions selected for a session
     */
    public ResponseValidator(QuestionService questions) { this.questions = questions; }

    /** Validates session timing, selected question ids, mandatory fields, and answer types.
     * @param session feedback session receiving the response
     * @param submittedAnswers submitted answer text keyed by question id
     * @return validated answers in the session's question order
     * @throws ValidationException when an answer is missing or does not match the form
     * @throws SessionClosedException when the session is not accepting answers
     */
    public List<Answer> validate(FeedbackSession session, Map<Long, String> submittedAnswers) {
        if (session == null) throw new ValidationException("Feedback session is required");
        LocalDateTime now = LocalDateTime.now();
        if (session.getStatus() != SessionStatus.OPEN || now.isBefore(session.getOpenAt())
                || !now.isBefore(session.getCloseAt())) {
            throw new SessionClosedException();
        }
        List<Long> selectedIds = session.getQuestionIds();
        if (selectedIds.isEmpty()) throw new ValidationException("This session has no questions");
        Map<Long, String> values = submittedAnswers == null ? Map.of() : submittedAnswers;
        Set<Long> selectedSet = new HashSet<>(selectedIds);
        if (!selectedSet.containsAll(values.keySet())) {
            throw new ValidationException("The form contains an unexpected question");
        }

        List<Answer> result = new ArrayList<>();
        for (Long id : selectedIds) {
            Question question = questions.getById(id);
            String value = values.get(id);
            question.validateAnswer(value);
            result.add(new Answer(String.valueOf(id), value == null ? "" : value.trim()));
        }
        return List.copyOf(result);
    }
}
