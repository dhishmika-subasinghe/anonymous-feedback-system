package com.sliit.feedback.service;

import com.sliit.feedback.domain.session.Lecturer;
import com.sliit.feedback.exception.ValidationException;
import com.sliit.feedback.repository.LecturerRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.util.List;

/** Applies validation and duplicate checks for lecturer administration. */
@Service
public class LecturerService {
    private final LecturerRepository lecturers;

    /** Creates the service with lecturer storage.
     * @param lecturers repository used to store and find lecturers
     */
    public LecturerService(LecturerRepository lecturers) { this.lecturers = lecturers; }

    /** Adds a lecturer and contact email.
     * @param name lecturer's name
     * @param email lecturer's contact email
     * @return the saved lecturer
     * @throws ValidationException when the details are invalid or the email is already used
     */
    public Lecturer create(String name, String email) { return save(new Lecturer(0, name, email)); }

    /** Updates a lecturer's name and contact email.
     * @param id id of the lecturer to update
     * @param name replacement lecturer name
     * @param email replacement contact email
     * @return the saved lecturer
     * @throws ValidationException when the lecturer is missing or the new details are invalid
     */
    public Lecturer update(long id, String name, String email) {
        Lecturer lecturer = require(id);
        lecturer.setName(name);
        lecturer.setEmail(email);
        return save(lecturer);
    }

    /** Finds a lecturer, or raises a validation message for a missing id.
     * @param id id of the lecturer to find
     * @return the matching lecturer
     * @throws ValidationException when the lecturer does not exist
     */
    public Lecturer require(long id) {
        Lecturer lecturer = lecturers.findById(id);
        if (lecturer == null) throw new ValidationException("Lecturer was not found");
        return lecturer;
    }

    /** Lists lecturers.
     * @return all saved lecturers
     */
    public List<Lecturer> listAll() { return lecturers.findAll(); }

    /** Deletes a lecturer that is not referenced by a feedback session.
     * @param id id of the lecturer to delete
     * @throws ValidationException when it is missing or used by a session
     */
    public void delete(long id) {
        try {
            if (!lecturers.deleteById(id)) throw new ValidationException("Lecturer was not found");
        } catch (DataIntegrityViolationException exception) {
            throw new ValidationException("This lecturer is used by a feedback session and cannot be deleted");
        }
    }

    private Lecturer save(Lecturer lecturer) {
        try {
            return lecturers.save(lecturer);
        } catch (DataIntegrityViolationException exception) {
            throw new ValidationException("Lecturer email is already in use or the lecturer is assigned to a session");
        }
    }
}
