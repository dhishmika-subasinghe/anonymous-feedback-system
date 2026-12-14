package com.sliit.feedback.domain.user;

import com.sliit.feedback.exception.ValidationException;

/**
 * Shared information for staff accounts.
 *
 * <p>This class is abstract so the application creates a specific account type
 * instead of a user with an unknown role.</p>
 */
public abstract class User {

    private long id;
    private String name;
    private String email;
    private String passwordHash;

    /**
     * Creates a staff account after validating its data.
     *
     * @param id saved account id, or 0 when not saved yet
     * @param name staff member's display name
     * @param email staff member's email address
     * @param passwordHash already-hashed password; never pass a plain password
     */
    protected User(long id, String name, String email, String passwordHash) {
        setId(id);
        setName(name);
        setEmail(email);
        setPasswordHash(passwordHash);
    }

    /** Gets the role supplied by the concrete account class.
     * @return this account's staff role
     */
    public abstract UserRole getRole();

    /** Gets the saved account id.
     * @return the account id, or 0 before saving
     */
    public long getId() {
        return id;
    }

    /**
     * Sets the account id.
     *
     * @param id positive saved id, or 0 before saving
     */
    public void setId(long id) {
        if (id < 0) {
            throw new ValidationException("User id cannot be negative");
        }
        this.id = id;
    }

    /** Gets the staff member's display name.
     * @return the account name
     */
    public String getName() {
        return name;
    }

    /**
     * Sets a non-empty display name of at most 100 characters.
     *
     * @param name display name
     */
    public void setName(String name) {
        if (name == null || name.trim().isEmpty() || name.trim().length() > 100) {
            throw new ValidationException("Name must contain 1 to 100 characters");
        }
        this.name = name.trim();
    }

    /** Gets the staff member's email address.
     * @return the account email
     */
    public String getEmail() {
        return email;
    }

    /**
     * Sets an email address in a basic valid format.
     *
     * @param email email address
     */
    public void setEmail(String email) {
        if (email == null || !email.trim().matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            throw new ValidationException("Email address is not valid");
        }
        this.email = email.trim();
    }

    /** Gets the stored password hash, never a plain password.
     * @return encoded password hash
     */
    public String getPasswordHash() {
        return passwordHash;
    }

    /**
     * Stores an already-hashed password value.
     *
     * @param passwordHash encoded password hash from the authentication service
     */
    public void setPasswordHash(String passwordHash) {
        if (passwordHash == null || passwordHash.trim().isEmpty()) {
            throw new ValidationException("Password hash must not be empty");
        }
        this.passwordHash = passwordHash.trim();
    }
}
