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

    /** Creates the service with lecturer storage. */
    public LecturerService(LecturerRepository lecturers) { this.lecturers = lecturers; }

    /** Adds a lecturer and contact email. */
    public Lecturer create(String name, String email) { return save(new Lecturer(0, name, email)); }

    /** Updates a lecturer's name and contact email. */
    public Lecturer update(long id, String name, String email) {
        Lecturer lecturer = require(id);
        lecturer.setName(name);
        lecturer.setEmail(email);
        return save(lecturer);
    }

    /** Finds a lecturer, or raises a validation message for a missing id. */
    public Lecturer require(long id) {
        Lecturer lecturer = lecturers.findById(id);
        if (lecturer == null) throw new ValidationException("Lecturer was not found");
        return lecturer;
    }

    /** Lists lecturers. */
    public List<Lecturer> listAll() { return lecturers.findAll(); }

    /** Deletes a lecturer that is not referenced by a feedback session. */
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
