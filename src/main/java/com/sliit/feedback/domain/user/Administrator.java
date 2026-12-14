package com.sliit.feedback.domain.user;

/** A staff account that manages questions, sessions, and report delivery. */
public class Administrator extends User {

    /** Creates an administrator account. */
    public Administrator(long id, String name, String email, String passwordHash) {
        super(id, name, email, passwordHash);
    }

    /** @return the administrator role */
    @Override
    public UserRole getRole() {
        return UserRole.ADMINISTRATOR;
    }
}
