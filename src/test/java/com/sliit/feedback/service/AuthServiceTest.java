package com.sliit.feedback.service;

import com.sliit.feedback.domain.user.Administrator;
import com.sliit.feedback.domain.user.User;
import com.sliit.feedback.domain.user.UserRole;
import com.sliit.feedback.exception.InvalidCredentialsException;
import com.sliit.feedback.repository.UserRepository;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class AuthServiceTest {

    @Test
    void authenticatesOnlyWhenTheStoredUserAndPasswordMatch() {
        UserRepository users = mock(UserRepository.class);
        PasswordHashingService hasher = mock(PasswordHashingService.class);
        User admin = new Administrator(4, "Synthetic Admin", "admin@example.test", "stored-hash");
        when(users.findByEmail("admin@example.test")).thenReturn(admin);
        when(hasher.matches("correct synthetic password", "stored-hash")).thenReturn(true);
        when(hasher.matches("wrong synthetic password", "stored-hash")).thenReturn(false);
        AuthService auth = new AuthService(users, hasher);

        assertEquals(UserRole.ADMINISTRATOR, auth.authenticate("admin@example.test",
                "correct synthetic password").getRole());
        assertThrows(InvalidCredentialsException.class,
                () -> auth.authenticate("admin@example.test", "wrong synthetic password"));
        assertThrows(InvalidCredentialsException.class,
                () -> auth.authenticate("missing@example.test", "some synthetic password"));
    }
}
