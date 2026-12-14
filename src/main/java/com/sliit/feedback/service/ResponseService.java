package com.sliit.feedback.service;

import com.sliit.feedback.domain.response.Answer;
import com.sliit.feedback.domain.response.Response;
import com.sliit.feedback.domain.session.FeedbackSession;
import com.sliit.feedback.repository.ResponseRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/** Validates a student's answers, consumes a one-use code, and saves an anonymous response. */
@Service
public class ResponseService {
    private final SessionService sessions;
    private final ResponseValidator validator;
    private final AccessCodeService accessCodes;
    private final ResponseRepository responses;

    /** Creates the submission service with session, validation, code, and response components.
     * @param sessions service that loads the feedback session
     * @param validator checks submitted answers against selected questions
     * @param accessCodes service that consumes one-use access codes
     * @param responses repository used to save anonymous answers
     */
    public ResponseService(SessionService sessions, ResponseValidator validator,
                           AccessCodeService accessCodes, ResponseRepository responses) {
        this.sessions = sessions;
        this.validator = validator;
        this.accessCodes = accessCodes;
        this.responses = responses;
    }

    /** Saves one anonymous response; student and access-code data are never stored with it.
     * @param sessionId id of the feedback session
     * @param accessCode one-use code submitted with the form
     * @param submittedAnswers map from question ids to submitted answer text
     */
    @Transactional
    public void submit(long sessionId, String accessCode, Map<Long, String> submittedAnswers) {
        FeedbackSession session = sessions.getById(sessionId);
        List<Answer> validAnswers = validator.validate(session, submittedAnswers);
        accessCodes.verifyAndConsume(accessCode, sessionId);
        responses.save(new Response(sessionId, LocalDate.now(), validAnswers));
    }
}
