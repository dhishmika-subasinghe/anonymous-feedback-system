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

    /**
     * Creates the service with session storage and question lookup services.
     *
     * @param repository session storage
     * @param questionService service used to check selected questions
     */
    public SessionService(SessionRepository repository, QuestionService questionService) {
        this.repository = repository;
        this.questionService = questionService;
    }

    /**
     * Creates a scheduled session and assigns its chosen active questions.
     *
     * @param moduleCode code of the module
     * @param moduleName name of the module
     * @param lecturerName lecturer in charge
     * @param lecturerEmail email for the approved report
     * @param semester semester label
     * @param openAt opening time
     * @param closeAt closing time
     * @param enrolment number of students enrolled
     * @param minResponses minimum responses needed for a report
     * @param questionIds ids of questions to include
     * @return the saved scheduled session
     * @throws ValidationException when session details or question selections are invalid
     * @throws com.sliit.feedback.exception.QuestionNotFoundException when a question id does not exist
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

    /**
     * Updates a scheduled session and its selected active questions.
     *
     * @param id id of the session to edit
     * @param moduleCode new module code
     * @param moduleName new module name
     * @param lecturerName new lecturer in charge
     * @param lecturerEmail new lecturer email
     * @param semester new semester label
     * @param openAt new opening time
     * @param closeAt new closing time
     * @param enrolment new enrolment count
     * @param minResponses new minimum response count
     * @param questionIds ids of the questions to include
     * @return the saved session
     * @throws SessionNotFoundException when the session id does not exist
     * @throws SessionStateException when the session is not scheduled
     * @throws ValidationException when the details or question selections are invalid
     * @throws com.sliit.feedback.exception.QuestionNotFoundException when a question id does not exist
     */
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

    /**
     * Finds a session by id.
     *
     * @param id id of the session
     * @return the matching session
     * @throws SessionNotFoundException when the id does not exist
     */
    public FeedbackSession getById(long id) {
        FeedbackSession session = repository.findById(id);
        if (session == null) {
            throw new SessionNotFoundException(id);
        }
        return session;
    }

    /**
     * Gets all saved sessions.
     *
     * @return all saved sessions
     */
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
