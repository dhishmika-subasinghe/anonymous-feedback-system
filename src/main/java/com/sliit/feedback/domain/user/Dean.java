package com.sliit.feedback.domain.user;

/** A staff account that reviews and approves generated reports. */
public class Dean extends User {

    /** Creates a Dean account.
     * @param id unique account id
     * @param name Dean's name
     * @param email sign-in email
     * @param passwordHash stored password hash
     */
    public Dean(long id, String name, String email, String passwordHash) {
        super(id, name, email, passwordHash);
    }

    /** @return the Dean role */
    @Override
    public UserRole getRole() {
        return UserRole.DEAN;
    }
}
