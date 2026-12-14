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

    /** Creates the service with semester storage.
     * @param semesters repository used to store and find semesters
     */
    public SemesterService(SemesterRepository semesters) { this.semesters = semesters; }

    /** Adds a semester label.
     * @param label semester name shown in the admin form
     * @return the saved semester
     * @throws ValidationException when the label is invalid or already used
     */
    public Semester create(String label) { return save(new Semester(0, label)); }

    /** Updates an existing semester label.
     * @param id id of the semester to update
     * @param label replacement semester label
     * @return the saved semester
     * @throws ValidationException when the semester is missing or the new label is invalid
     */
    public Semester update(long id, String label) {
        Semester semester = require(id);
        semester.setLabel(label);
        return save(semester);
    }

    /** Finds a semester, or raises a validation message for a missing id.
     * @param id id of the semester to find
     * @return the matching semester
     * @throws ValidationException when the semester does not exist
     */
    public Semester require(long id) {
        Semester semester = semesters.findById(id);
        if (semester == null) throw new ValidationException("Semester was not found");
        return semester;
    }

    /** Lists semesters.
     * @return all saved semesters
     */
    public List<Semester> listAll() { return semesters.findAll(); }

    /** Deletes a semester that is not referenced by a session.
     * @param id id of the semester to delete
     * @throws ValidationException when it is missing or used by a session
     */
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
