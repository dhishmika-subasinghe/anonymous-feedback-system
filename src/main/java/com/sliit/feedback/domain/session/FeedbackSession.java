package com.sliit.feedback.domain.session;

import com.sliit.feedback.exception.SessionStateException;
import com.sliit.feedback.exception.ValidationException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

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

    public FeedbackSession(String moduleCode, String moduleName, String lecturerName,
                           String lecturerEmail, String semester,
                           LocalDateTime openAt, LocalDateTime closeAt,
                           int enrolment, int minResponses) {

        // check every value first, a wrong value throws ValidationException
        this.moduleCode = checkText(moduleCode, "Module code").toUpperCase();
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
     * Replaces all session details while the session is still scheduled.
     * The constructor checks the new values before any old value is replaced.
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

    /** Sets the questions of this session. Only allowed before the session opens. */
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

    /** SCHEDULED -> OPEN */
    public void open() {
        if (status != SessionStatus.SCHEDULED) {
            throw new SessionStateException("Only a scheduled session can be opened (status is " + status + ")");
        }
        status = SessionStatus.OPEN;
    }

    /** OPEN -> CLOSED */
    public void close() {
        if (status != SessionStatus.OPEN) {
            throw new SessionStateException("Only an open session can be closed (status is " + status + ")");
        }
        status = SessionStatus.CLOSED;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getModuleCode() {
        return moduleCode;
    }

    public String getModuleName() {
        return moduleName;
    }

    public String getLecturerName() {
        return lecturerName;
    }

    public String getLecturerEmail() {
        return lecturerEmail;
    }

    public String getSemester() {
        return semester;
    }

    public LocalDateTime getOpenAt() {
        return openAt;
    }

    public LocalDateTime getCloseAt() {
        return closeAt;
    }

    public int getEnrolment() {
        return enrolment;
    }

    public int getMinResponses() {
        return minResponses;
    }

    public SessionStatus getStatus() {
        return status;
    }

    /** Returns a copy so other classes cannot change our list. */
    public List<Long> getQuestionIds() {
        return new ArrayList<>(questionIds);
    }

    public int getQuestionCount() {
        return questionIds.size();
    }
}
