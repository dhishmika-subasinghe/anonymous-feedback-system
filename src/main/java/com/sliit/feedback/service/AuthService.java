package com.sliit.feedback.service;

import com.sliit.feedback.domain.user.Administrator;
import com.sliit.feedback.domain.user.Dean;
import com.sliit.feedback.domain.user.LecturerInCharge;
import com.sliit.feedback.domain.user.User;
import com.sliit.feedback.domain.user.UserRole;
import com.sliit.feedback.exception.InvalidCredentialsException;
import com.sliit.feedback.exception.ValidationException;
import com.sliit.feedback.repository.UserRepository;
import org.springframework.stereotype.Service;

/** Authenticates staff and stores only salted password hashes. */
@Service
public class AuthService {
    private final UserRepository users;
    private final PasswordHashingService passwordHasher;

    /** Creates the authentication service with staff storage and password hashing.
     * @param users repository used to find and save staff accounts
     * @param passwordHasher service that hashes and checks passwords
     */
    public AuthService(UserRepository users, PasswordHashingService passwordHasher) {
        this.users = users;
        this.passwordHasher = passwordHasher;
    }

    /** Validates a staff password and returns the matching role-bearing user.
     * @param email staff account email
     * @param password plain password supplied at sign-in
     * @return the authenticated staff account
     * @throws InvalidCredentialsException when the email or password is incorrect
     */
    public User authenticate(String email, String password) {
        if (email == null || password == null) throw new InvalidCredentialsException();
        User user = users.findByEmail(email.trim());
        if (user == null || !passwordHasher.matches(password, user.getPasswordHash())) {
            throw new InvalidCredentialsException();
        }
        return user;
    }

    /** Creates a staff account from a plain password, hashing it before storage.
     * @param role staff role for the new account
     * @param name staff member's display name
     * @param email staff member's email address
     * @param password plain password to hash before storage
     * @return the saved staff account
     * @throws ValidationException when required account data is invalid or the email is already used
     */
    public User createAccount(UserRole role, String name, String email, String password) {
        if (role == null) throw new ValidationException("Staff role is required");
        if (email == null || users.findByEmail(email.trim()) != null) {
            throw new ValidationException("A staff account with that email already exists");
        }
        String hash = passwordHasher.hash(password);
        User user = switch (role) {
            case ADMINISTRATOR -> new Administrator(0, name, email, hash);
            case DEAN -> new Dean(0, name, email, hash);
            case LECTURER_IN_CHARGE -> new LecturerInCharge(0, name, email, hash);
        };
        return users.save(user);
    }
}
