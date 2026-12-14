package com.sliit.feedback.domain.user;

import com.sliit.feedback.exception.ValidationException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class UserDomainTest {

    @Test
    void eachConcreteUserReportsItsRole() {
        User administrator = new Administrator(0, "Sample Admin", "admin@example.test", "hash-value");
        User dean = new Dean(0, "Sample Dean", "dean@example.test", "hash-value");
        User lecturer = new LecturerInCharge(0, "Sample Lecturer", "lecturer@example.test", "hash-value");

        assertEquals(UserRole.ADMINISTRATOR, administrator.getRole());
        assertEquals(UserRole.DEAN, dean.getRole());
        assertEquals(UserRole.LECTURER_IN_CHARGE, lecturer.getRole());
    }

    @Test
    void userKeepsTrimmedStaffDetailsAndHashedPassword() {
        User user = new Administrator(5, "  Sample Admin  ", " admin@example.test ", "  hash-value  ");

        assertEquals(5, user.getId());
        assertEquals("Sample Admin", user.getName());
        assertEquals("admin@example.test", user.getEmail());
        assertEquals("hash-value", user.getPasswordHash());
    }

    @Test
    void invalidStaffDetailsAreRejected() {
        assertThrows(ValidationException.class,
                () -> new Administrator(-1, "Sample Admin", "admin@example.test", "hash-value"));
        assertThrows(ValidationException.class,
                () -> new Administrator(0, " ", "admin@example.test", "hash-value"));
        assertThrows(ValidationException.class,
                () -> new Administrator(0, "Sample Admin", "not-an-email", "hash-value"));
        assertThrows(ValidationException.class,
                () -> new Administrator(0, "Sample Admin", "admin@example.test", " "));
    }
}
