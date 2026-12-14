package com.sliit.feedback.repository;

import com.sliit.feedback.domain.response.AccessCode;

import java.util.List;

/** Storage operations for one-use hashed codes, separate from response storage. */
public interface AccessCodeRepository {
    /** Stores a batch of newly generated access-code hashes. */
    void saveAll(List<AccessCode> accessCodes);

    /** Finds a code record by its hash, or returns null when it is unknown. */
    AccessCode findByHash(String codeHash);

    /** Atomically marks a matching, unused code as used. */
    boolean consume(String codeHash, long sessionId);

    /** Returns unused codes in a randomized order for authorized administration. */
    List<AccessCode> findUnusedBySessionShuffled(long sessionId);

    /** Counts the unused codes for one session. */
    long countUnusedBySession(long sessionId);
}
