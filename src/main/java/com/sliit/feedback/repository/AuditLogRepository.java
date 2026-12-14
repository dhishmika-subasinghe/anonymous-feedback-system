package com.sliit.feedback.repository;

import com.sliit.feedback.domain.report.AuditLogEntry;

import java.util.List;

/** Storage operations for staff audit events without student response details. */
public interface AuditLogRepository extends Repository<AuditLogEntry, Long> {
    /** Lists audit events recorded by one staff account.
     * @param actorUserId id of the staff account
     * @return matching audit events
     */
    List<AuditLogEntry> findByActorUserId(long actorUserId);
}
