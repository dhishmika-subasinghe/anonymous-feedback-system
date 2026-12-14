package com.sliit.feedback.domain.response;

import com.sliit.feedback.exception.ValidationException;

import java.time.LocalDate;

/** Stores only a one-way hash of a student access code. */
public final class AccessCode {
    private final String codeHash;
    private final long sessionId;
    private final LocalDate createdDate;
    private final boolean used;

    /**
     * Creates a code record without retaining the original code.
     * @param codeHash SHA-256 hash of the raw access code
     * @param sessionId feedback session this code permits
     * @param createdDate calendar date the code was created
     * @param used whether the code has been consumed
     */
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

    /** Gets the one-way code hash stored by the application.
     * @return stored hash
     */
    public String getCodeHash() { return codeHash; }

    /** Gets the feedback session this code permits.
     * @return session identifier
     */
    public long getSessionId() { return sessionId; }

    /** Gets the calendar date this code was created.
     * @return creation date
     */
    public LocalDate getCreatedDate() { return createdDate; }

    /** Checks whether the code has already been consumed.
     * @return true when the code was used
     */
    public boolean isUsed() { return used; }
}
