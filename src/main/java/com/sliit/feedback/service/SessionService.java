package com.sliit.feedback.service;

import com.sliit.feedback.domain.question.Question;
import com.sliit.feedback.domain.session.FeedbackSession;
import com.sliit.feedback.domain.session.SessionStatus;
import com.sliit.feedback.exception.SessionNotFoundException;
import com.sliit.feedback.exception.SessionStateException;
import com.sliit.feedback.exception.ValidationException;
import com.sliit.feedback.repository.SessionRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * The rules for creating feedback sessions (FR7, FR8).
 * Opening and closing is done by SessionScheduler.
 */
@Service
public class SessionService {

    private final SessionRepository repository;
    private final QuestionService questionService;

    public SessionService(SessionRepository repository, QuestionService questionService) {
        this.repository = repository;
        this.questionService = questionService;
    }

    /**
     * Creates a new session (status SCHEDULED) and gives it the chosen questions.
     * Throws ValidationException if something is wrong.
     */
    public synchronized FeedbackSession create(String moduleCode, String moduleName,
                                               String lecturerName, String lecturerEmail,
                                               String semester, LocalDateTime openAt,
                                               LocalDateTime closeAt, int enrolment,
                                               int minResponses, List<Long> questionIds) {

        // the constructor checks all the details
        FeedbackSession session = new FeedbackSession(moduleCode, moduleName, lecturerName,
                lecturerEmail, semester, openAt, closeAt, enrolment, minResponses);

        // a session that is already over makes no sense
        if (!session.getCloseAt().isAfter(LocalDateTime.now())) {
            throw new ValidationException("Close time must be in the future");
        }

        checkQuestions(questionIds);
        session.assignQuestions(questionIds);
        return repository.save(session);
    }

    /** Updates the details and selected questions of a scheduled session. */
    public synchronized FeedbackSession edit(long id, String moduleCode, String moduleName,
                                             String lecturerName, String lecturerEmail,
                                             String semester, LocalDateTime openAt,
                                             LocalDateTime closeAt, int enrolment,
                                             int minResponses, List<Long> questionIds) {
        FeedbackSession session = getById(id);
        if (session.getStatus() != SessionStatus.SCHEDULED) {
            throw new SessionStateException("Only a scheduled session can be edited");
        }

        if (closeAt == null || !closeAt.isAfter(LocalDateTime.now())) {
            throw new ValidationException("Close time must be in the future");
        }

        checkQuestions(questionIds);
        session.updateDetails(moduleCode, moduleName, lecturerName, lecturerEmail,
                semester, openAt, closeAt, enrolment, minResponses);
        session.assignQuestions(questionIds);
        return repository.save(session);
    }

    /** Finds a session or throws SessionNotFoundException. */
    public FeedbackSession getById(long id) {
        FeedbackSession session = repository.findById(id);
        if (session == null) {
            throw new SessionNotFoundException(id);
        }
        return session;
    }

    public List<FeedbackSession> listAll() {
        return repository.findAll();
    }

    // every chosen question must exist and must be active
    private void checkQuestions(List<Long> questionIds) {
        if (questionIds == null || questionIds.isEmpty()) {
            throw new ValidationException("Select at least one question");
        }
        for (Long id : questionIds) {
            if (id == null) {
                throw new ValidationException("Question selection is invalid");
            }
            Question question = questionService.getById(id);   // throws if it does not exist
            if (!question.isActive()) {
                throw new ValidationException("Question " + id + " is not active");
            }
        }
    }
}
