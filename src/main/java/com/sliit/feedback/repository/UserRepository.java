package com.sliit.feedback.repository;

import com.sliit.feedback.domain.user.User;

/** Storage operations for staff accounts. */
public interface UserRepository extends Repository<User, Long> {
    /** Finds a staff account by its unique email address.
     * @param email sign-in email to find
     * @return matching staff account, or {@code null} if none exists
     */
    User findByEmail(String email);
}
