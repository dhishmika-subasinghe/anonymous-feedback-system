package com.sliit.feedback.domain.session;

import com.sliit.feedback.exception.ValidationException;

/** A named academic semester used to group feedback sessions. */
public class Semester {

    private long id;
    private String label;

    /** Creates a semester with its display label. */
    public Semester(long id, String label) {
        setId(id);
        setLabel(label);
    }

    /** @return saved semester id, or 0 before saving */
    public long getId() {
        return id;
    }

    /** Sets a non-negative semester id. */
    public void setId(long id) {
        if (id < 0) {
            throw new ValidationException("Semester id cannot be negative");
        }
        this.id = id;
    }

    /** @return the semester display label */
    public String getLabel() {
        return label;
    }

    /** Sets a non-empty semester display label. */
    public void setLabel(String label) {
        if (label == null || label.trim().isEmpty() || label.trim().length() > 50) {
            throw new ValidationException("Semester label must contain 1 to 50 characters");
        }
        this.label = label.trim();
    }
}
