package com.sliit.feedback.domain.session;

import com.sliit.feedback.exception.ValidationException;

/** A lecturer who may be selected as the lecturer in charge of a module. */
public class Lecturer {

    private long id;
    private String name;
    private String email;

    /** Creates a lecturer after checking the name and email address.
     * @param id saved lecturer id, or 0 before saving
     * @param name lecturer display name
     * @param email lecturer contact email
     */
    public Lecturer(long id, String name, String email) {
        setId(id);
        setName(name);
        setEmail(email);
    }

    /** Gets the saved lecturer id.
     * @return the lecturer id, or 0 before saving
     */
    public long getId() {
        return id;
    }

    /** Sets a non-negative lecturer id.
     * @param id saved lecturer id
     * @throws ValidationException when the id is negative
     */
    public void setId(long id) {
        if (id < 0) {
            throw new ValidationException("Lecturer id cannot be negative");
        }
        this.id = id;
    }

    /** Gets the lecturer display name.
     * @return the lecturer name
     */
    public String getName() {
        return name;
    }

    /** Sets a non-empty lecturer name.
     * @param name lecturer display name to store
     * @throws ValidationException when the name is blank or too long
     */
    public void setName(String name) {
        if (name == null || name.trim().isEmpty() || name.trim().length() > 100) {
            throw new ValidationException("Lecturer name must contain 1 to 100 characters");
        }
        this.name = name.trim();
    }

    /** Gets the lecturer contact email address.
     * @return the email address
     */
    public String getEmail() {
        return email;
    }

    /** Sets an email address in a basic valid format.
     * @param email lecturer email address to store
     * @throws ValidationException when the address is malformed
     */
    public void setEmail(String email) {
        if (email == null || !email.trim().matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            throw new ValidationException("Lecturer email is not valid");
        }
        this.email = email.trim();
    }
}
