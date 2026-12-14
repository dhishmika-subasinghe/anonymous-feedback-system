package com.sliit.feedback.domain.user;

/** A staff account that receives an approved module feedback report. */
public class LecturerInCharge extends User {

    /** Creates a Lecturer in Charge account. */
    public LecturerInCharge(long id, String name, String email, String passwordHash) {
        super(id, name, email, passwordHash);
    }

    /** @return the Lecturer in Charge role */
    @Override
    public UserRole getRole() {
        return UserRole.LECTURER_IN_CHARGE;
    }
}
