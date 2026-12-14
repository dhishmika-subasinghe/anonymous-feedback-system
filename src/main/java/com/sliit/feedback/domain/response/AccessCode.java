package com.sliit.feedback.domain.response;

import com.sliit.feedback.exception.ValidationException;

import java.time.LocalDate;

/** Stores only a one-way hash of a student access code. */
public final class AccessCode {
    private final String codeHash;
    private final long sessionId;
    private final LocalDate createdDate;
    private final boolean used;

    /** Creates a code record without retaining the original code. */
    public AccessCode(String codeHash, long sessionId, LocalDate createdDate, boolean used) {
        if (codeHash == null || !codeHash.matches("[a-fA-F0-9]{64}")) {
            throw new ValidationException("Access code hash must be a SHA-256 hex string");
        }
        if (sessionId < 1 || createdDate == null) {
            throw new ValidationException("Access code session and creation date are required");
        }
        this.codeHash = codeHash.toLowerCase(java.util.Locale.ROOT);
        this.sessionId = sessionId;
        this.createdDate = createdDate;
        this.used = used;
    }

    /** @return the one-way code hash stored by the application */
    public String getCodeHash() { return codeHash; }

    /** @return the feedback session this code permits */
    public long getSessionId() { return sessionId; }

    /** @return the calendar date this code was created */
    public LocalDate getCreatedDate() { return createdDate; }

    /** @return whether the code has already been consumed */
    public boolean isUsed() { return used; }
}
