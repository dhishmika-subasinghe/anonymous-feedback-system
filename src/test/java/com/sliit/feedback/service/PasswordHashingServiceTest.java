package com.sliit.feedback.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PasswordHashingServiceTest {

    private final PasswordHashingService hasher = new PasswordHashingService(10000);

    @Test
    void hashesUseDifferentSaltsAndOnlyMatchTheirPassword() {
        String first = hasher.hash("Synthetic-test-password-1");
        String second = hasher.hash("Synthetic-test-password-1");

        assertNotEquals(first, second);
        assertTrue(hasher.matches("Synthetic-test-password-1", first));
        assertFalse(hasher.matches("different-test-password", first));
        assertFalse(hasher.matches("Synthetic-test-password-1", "not-a-valid-hash"));
    }
}
