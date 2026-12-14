package com.sliit.feedback.domain.session;

import com.sliit.feedback.exception.SessionStateException;
import com.sliit.feedback.exception.ValidationException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * One feedback window for one module, one lecturer and one semester.
 * The details are checked by the constructor. They can be changed as one group
 * while the session is still scheduled. The status and question list also change
 * only through the methods below (encapsulation).
 */
public class FeedbackSession {

    private long id;                          // 0 means "not saved yet"
    private String moduleCode;
    private String moduleName;
    private String lecturerName;
    private String lecturerEmail;       // the report is emailed here after approval
    private String semester;
    private LocalDateTime openAt;
    private LocalDateTime closeAt;
    private int enrolment;              // number of students, used for the response rate
    private int minResponses;           // fewer responses than this = no report (anonymity)
    private SessionStatus status;
    private final List<Long> questionIds = new ArrayList<>();

    /**
     * Creates a scheduled session after checking its details.
     *
     * @param moduleCode code of the module receiving feedback
     * @param moduleName name of the module
     * @param lecturerName lecturer in charge
     * @param lecturerEmail email for the approved report
     * @param semester semester label
     * @param openAt time when the session may open
     * @param closeAt time when the session must close
     * @param enrolment number of students enrolled in the module
     * @param minResponses minimum responses needed for a report
     * @throws ValidationException when a detail is missing or outside its allowed range
     */
    public FeedbackSession(String moduleCode, String moduleName, String lecturerName,
                           String lecturerEmail, String semester,
                           LocalDateTime openAt, LocalDateTime closeAt,
                           int enrolment, int minResponses) {

        // check every value first, a wrong value throws ValidationException
        this.moduleCode = checkText(moduleCode, "Module code").toUpperCase(Locale.ROOT);
        this.moduleName = checkText(moduleName, "Module name");
        this.lecturerName = checkText(lecturerName, "Lecturer name");
        this.lecturerEmail = checkText(lecturerEmail, "Lecturer email");
        if (!isValidEmail(this.lecturerEmail)) {
            throw new ValidationException("Lecturer email is not a valid email address");
        }
        this.semester = checkText(semester, "Semester");

        if (openAt == null || closeAt == null) {
            throw new ValidationException("Open and close date and time are required");
        }
        if (!closeAt.isAfter(openAt)) {
            throw new ValidationException("Close time must be after open time");
        }
        this.openAt = openAt;
        this.closeAt = closeAt;

        if (enrolment < 1) {
            throw new ValidationException("Enrolment must be at least 1");
        }
        if (minResponses < 1) {
            throw new ValidationException("Minimum responses must be at least 1");
        }
        if (minResponses > enrolment) {
            throw new ValidationException("Minimum responses cannot be more than the enrolment");
        }
        this.enrolment = enrolment;
        this.minResponses = minResponses;

        this.status = SessionStatus.SCHEDULED;   // every new session starts as SCHEDULED
    }

    /**
     * Creates a session from the module, lecturer, and semester domain objects.
     * The original text-based constructor remains available for the current admin form.
     *
     * @param module module receiving feedback
     * @param lecturer lecturer in charge
     * @param semester academic semester
     * @param openAt time when the session may open
     * @param closeAt time when the session must close
     * @param enrolment number of students enrolled in the module
     * @param minResponses minimum responses needed for a report
     */
    public FeedbackSession(Module module, Lecturer lecturer, Semester semester,
                           LocalDateTime openAt, LocalDateTime closeAt,
                           int enrolment, int minResponses) {
        this(module == null ? null : module.getCode(),
                module == null ? null : module.getName(),
                lecturer == null ? null : lecturer.getName(),
                lecturer == null ? null : lecturer.getEmail(),
                semester == null ? null : semester.getLabel(),
                openAt, closeAt, enrolment, minResponses);
    }

    /** Rebuilds a saved session from stored fields without bypassing the normal validation rules.
     *
     * @param id saved session id
     * @param moduleCode code of the module receiving feedback
     * @param moduleName name of the module
     * @param lecturerName name of the lecturer in charge
     * @param lecturerEmail email for the approved report
     * @param semester semester label
     * @param openAt scheduled opening time
     * @param closeAt scheduled closing time
     * @param enrolment number of students enrolled
     * @param minResponses minimum responses needed for a report
     * @param status saved session status
     * @param questionIds selected question ids
     * @return the restored session
     */
    public static FeedbackSession restore(long id, String moduleCode, String moduleName,
                                          String lecturerName, String lecturerEmail, String semester,
                                          LocalDateTime openAt, LocalDateTime closeAt, int enrolment,
                                          int minResponses, SessionStatus status, List<Long> questionIds) {
        if (status == null) {
            throw new ValidationException("Session status is required");
        }
        FeedbackSession session = new FeedbackSession(moduleCode, moduleName, lecturerName, lecturerEmail,
                semester, openAt, closeAt, enrolment, minResponses);
        session.setId(id);
        if (questionIds != null && !questionIds.isEmpty()) {
            session.assignQuestions(questionIds);
        }
        if (status == SessionStatus.OPEN || status == SessionStatus.CLOSED) {
            session.open();
        }
        if (status == SessionStatus.CLOSED) {
            session.close();
        }
        return session;
    }

    /**
     * Replaces all session details while the session is still scheduled.
     * The constructor checks the new values before any old value is replaced.
     *
     * @param moduleCode new module code
     * @param moduleName new module name
     * @param lecturerName new lecturer in charge
     * @param lecturerEmail new lecturer email
     * @param semester new semester label
     * @param openAt new opening time
     * @param closeAt new closing time
     * @param enrolment new enrolment count
     * @param minResponses new minimum response count
     * @throws SessionStateException when the session is not scheduled
     * @throws ValidationException when any new detail is invalid
     */
    public void updateDetails(String moduleCode, String moduleName, String lecturerName,
                              String lecturerEmail, String semester,
                              LocalDateTime openAt, LocalDateTime closeAt,
                              int enrolment, int minResponses) {
        if (status != SessionStatus.SCHEDULED) {
            throw new SessionStateException("Only a scheduled session can be edited");
        }

        FeedbackSession updated = new FeedbackSession(moduleCode, moduleName, lecturerName,
                lecturerEmail, semester, openAt, closeAt, enrolment, minResponses);

        this.moduleCode = updated.moduleCode;
        this.moduleName = updated.moduleName;
        this.lecturerName = updated.lecturerName;
        this.lecturerEmail = updated.lecturerEmail;
        this.semester = updated.semester;
        this.openAt = updated.openAt;
        this.closeAt = updated.closeAt;
        this.enrolment = updated.enrolment;
        this.minResponses = updated.minResponses;
    }

    // returns the text without spaces at the ends, or throws if it is empty
    private String checkText(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new ValidationException(fieldName + " must not be empty");
        }
        return value.trim();
    }

    // very simple email check: something@something.something
    private boolean isValidEmail(String email) {
        int at = email.indexOf('@');
        int lastDot = email.lastIndexOf('.');
        return at > 0 && lastDot > at + 1 && lastDot < email.length() - 1 && !email.contains(" ");
    }

    /**
     * Replaces the selected questions before the session opens.
     *
     * @param ids question ids to use, with duplicates ignored
     * @throws SessionStateException when the session is not scheduled
     * @throws ValidationException when no questions are supplied
     */
    public void assignQuestions(List<Long> ids) {
        if (status != SessionStatus.SCHEDULED) {
            throw new SessionStateException("Questions can only be changed before the session opens");
        }
        if (ids == null || ids.isEmpty()) {
            throw new ValidationException("A session needs at least one question");
        }
        questionIds.clear();
        for (Long id : ids) {
            if (!questionIds.contains(id)) {   // do not add the same question twice
                questionIds.add(id);
            }
        }
    }

    /**
     * Changes the status from SCHEDULED to OPEN.
     *
     * @throws SessionStateException when the session is not scheduled
     */
    public void open() {
        if (status != SessionStatus.SCHEDULED) {
            throw new SessionStateException("Only a scheduled session can be opened (status is " + status + ")");
        }
        status = SessionStatus.OPEN;
    }

    /**
     * Changes the status from OPEN to CLOSED.
     *
     * @throws SessionStateException when the session is not open
     */
    public void close() {
        if (status != SessionStatus.OPEN) {
            throw new SessionStateException("Only an open session can be closed (status is " + status + ")");
        }
        status = SessionStatus.CLOSED;
    }

    /**
     * Gets the id assigned when this session is saved.
     *
     * @return the saved session id
     */
    public long getId() {
        return id;
    }

    /**
     * Sets the id assigned by the repository.
     *
     * @param id saved session id
     */
    public void setId(long id) {
        this.id = id;
    }

    /**
     * Gets the code of the module receiving feedback.
     *
     * @return the module code
     */
    public String getModuleCode() {
        return moduleCode;
    }

    /**
     * Gets the name of the module receiving feedback.
     *
     * @return the module name
     */
    public String getModuleName() {
        return moduleName;
    }

    /**
     * Gets the lecturer in charge of the module.
     *
     * @return the lecturer name
     */
    public String getLecturerName() {
        return lecturerName;
    }

    /**
     * Gets the lecturer-in-charge email for the approved report.
     *
     * @return the lecturer email
     */
    public String getLecturerEmail() {
        return lecturerEmail;
    }

    /**
     * Gets the semester label for this session.
     *
     * @return the semester label
     */
    public String getSemester() {
        return semester;
    }

    /**
     * Gets the time when the session is scheduled to open.
     *
     * @return the opening time
     */
    public LocalDateTime getOpenAt() {
        return openAt;
    }

    /**
     * Gets the time when the session is scheduled to close.
     *
     * @return the closing time
     */
    public LocalDateTime getCloseAt() {
        return closeAt;
    }

    /**
     * Gets the number of students enrolled in the module.
     *
     * @return the enrolment count
     */
    public int getEnrolment() {
        return enrolment;
    }

    /**
     * Gets the minimum responses needed before a report can be made.
     *
     * @return the minimum response count
     */
    public int getMinResponses() {
        return minResponses;
    }

    /**
     * Gets the current status of this session.
     *
     * @return the session status
     */
    public SessionStatus getStatus() {
        return status;
    }

    /**
     * Gets the ids of questions selected for this session.
     *
     * @return a copy of the selected question ids
     */
    public List<Long> getQuestionIds() {
        return new ArrayList<>(questionIds);
    }

    /**
     * Counts the different questions assigned to this session.
     *
     * @return the number of selected questions
     */
    public int getQuestionCount() {
        return questionIds.size();
    }
}
