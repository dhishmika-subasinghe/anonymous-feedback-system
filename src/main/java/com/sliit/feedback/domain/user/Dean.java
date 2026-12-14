package com.sliit.feedback.domain.user;

/** A staff account that reviews and approves generated reports. */
public class Dean extends User {

    /** Creates a Dean account. */
    public Dean(long id, String name, String email, String passwordHash) {
        super(id, name, email, passwordHash);
    }

    /** @return the Dean role */
    @Override
    public UserRole getRole() {
        return UserRole.DEAN;
    }
}
