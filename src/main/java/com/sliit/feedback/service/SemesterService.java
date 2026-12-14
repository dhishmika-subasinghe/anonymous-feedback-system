package com.sliit.feedback.service;

import com.sliit.feedback.domain.session.Semester;
import com.sliit.feedback.exception.ValidationException;
import com.sliit.feedback.repository.SemesterRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.util.List;

/** Applies validation and duplicate checks for semester administration. */
@Service
public class SemesterService {
    private final SemesterRepository semesters;

    /** Creates the service with semester storage. */
    public SemesterService(SemesterRepository semesters) { this.semesters = semesters; }

    /** Adds a semester label. */
    public Semester create(String label) { return save(new Semester(0, label)); }

    /** Updates an existing semester label. */
    public Semester update(long id, String label) {
        Semester semester = require(id);
        semester.setLabel(label);
        return save(semester);
    }

    /** Finds a semester, or raises a validation message for a missing id. */
    public Semester require(long id) {
        Semester semester = semesters.findById(id);
        if (semester == null) throw new ValidationException("Semester was not found");
        return semester;
    }

    /** Lists semesters. */
    public List<Semester> listAll() { return semesters.findAll(); }

    /** Deletes a semester that is not referenced by a session. */
    public void delete(long id) {
        try {
            if (!semesters.deleteById(id)) throw new ValidationException("Semester was not found");
        } catch (DataIntegrityViolationException exception) {
            throw new ValidationException("This semester is used by a feedback session and cannot be deleted");
        }
    }

    private Semester save(Semester semester) {
        try {
            return semesters.save(semester);
        } catch (DataIntegrityViolationException exception) {
            throw new ValidationException("Semester label is already in use or assigned to a session");
        }
    }
}
