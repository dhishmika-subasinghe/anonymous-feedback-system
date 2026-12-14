package com.sliit.feedback.repository;

import com.sliit.feedback.domain.response.AccessCode;

import java.util.List;

/** Storage operations for one-use hashed codes, separate from response storage. */
public interface AccessCodeRepository {
    /**
     * Stores a batch of newly generated access-code hashes.
     * @param accessCodes hashed codes to save
     */
    void saveAll(List<AccessCode> accessCodes);

    /**
     * Finds a code record by its hash, or returns null when it is unknown.
     * @param codeHash one-way hash to find
     * @return matching record, or {@code null}
     */
    AccessCode findByHash(String codeHash);

    /**
     * Atomically marks a matching, unused code as used.
     * @param codeHash one-way code hash
     * @param sessionId expected session identifier
     * @return true when the unused code was consumed
     */
    boolean consume(String codeHash, long sessionId);

    /**
     * Returns unused codes in a randomized order for authorized administration.
     * @param sessionId session whose unused codes are requested
     * @return unused records in a randomized order
     */
    List<AccessCode> findUnusedBySessionShuffled(long sessionId);

    /**
     * Counts the unused codes for one session.
     * @param sessionId session to count
     * @return number of unused codes
     */
    long countUnusedBySession(long sessionId);
}
