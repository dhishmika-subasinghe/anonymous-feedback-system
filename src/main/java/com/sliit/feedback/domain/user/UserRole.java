package com.sliit.feedback.domain.user;

/** The roles that can sign in to the administration workflow. */
public enum UserRole {
    /** Staff member who administers questions and sessions. */
    ADMINISTRATOR,
    /** Staff member who reviews reports. */
    DEAN,
    /** Lecturer who receives approved reports. */
    LECTURER_IN_CHARGE
}
