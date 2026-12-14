package com.sliit.feedback.domain.report;

import com.sliit.feedback.exception.ValidationException;

import java.time.LocalDateTime;

/** A record of a staff action using a fixed action code, without free-text student data. */
public class AuditLogEntry {

    private long id;
    private final long actorUserId;
    private final LocalDateTime occurredAt;
    private final String action;

    /**
     * Creates an immutable audit event for a staff account.
     *
     * @param id saved audit entry id, or 0 before saving
     * @param actorUserId staff account that performed the action
     * @param occurredAt time the action occurred
     * @param action short action name
     */
    public AuditLogEntry(long id, long actorUserId, LocalDateTime occurredAt,
                         String action) {
        setId(id);
        if (actorUserId < 1) {
            throw new ValidationException("Audit actor id must be positive");
        }
        if (occurredAt == null) {
            throw new ValidationException("Audit time is required");
        }
        if (action == null || !action.matches("[A-Z][A-Z0-9_]{0,99}")) {
            throw new ValidationException("Audit action must be an uppercase action code");
        }
        this.actorUserId = actorUserId;
        this.occurredAt = occurredAt;
        this.action = action.trim();
    }

    /** Gets the saved audit entry id.
     * @return the audit entry id, or 0 before saving
     */
    public long getId() {
        return id;
    }

    /** Sets a non-negative saved audit entry id.
     * @param id saved audit entry id
     * @throws ValidationException when the id is negative
     */
    public void setId(long id) {
        if (id < 0) {
            throw new ValidationException("Audit id cannot be negative");
        }
        this.id = id;
    }

    /** Gets the staff user id that performed the action.
     * @return the staff account id
     */
    public long getActorUserId() {
        return actorUserId;
    }

    /** Gets when the action occurred.
     * @return the action time
     */
    public LocalDateTime getOccurredAt() {
        return occurredAt;
    }

    /** Gets the short action code.
     * @return the action name
     */
    public String getAction() {
        return action;
    }
}
