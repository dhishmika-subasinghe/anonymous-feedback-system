package com.sliit.feedback.domain.session;

import com.sliit.feedback.exception.ValidationException;

/** A named academic semester used to group feedback sessions. */
public class Semester {

    private long id;
    private String label;

    /** Creates a semester with its display label.
     * @param id saved semester id, or 0 before saving
     * @param label semester display label
     */
    public Semester(long id, String label) {
        setId(id);
        setLabel(label);
    }

    /** Gets the saved semester id.
     * @return the semester id, or 0 before saving
     */
    public long getId() {
        return id;
    }

    /** Sets a non-negative semester id.
     * @param id saved semester id
     * @throws ValidationException when the id is negative
     */
    public void setId(long id) {
        if (id < 0) {
            throw new ValidationException("Semester id cannot be negative");
        }
        this.id = id;
    }

    /** Gets the semester display label.
     * @return the semester label
     */
    public String getLabel() {
        return label;
    }

    /** Sets a non-empty semester display label.
     * @param label semester label to store
     * @throws ValidationException when the label is blank or too long
     */
    public void setLabel(String label) {
        if (label == null || label.trim().isEmpty() || label.trim().length() > 50) {
            throw new ValidationException("Semester label must contain 1 to 50 characters");
        }
        this.label = label.trim();
    }
}
