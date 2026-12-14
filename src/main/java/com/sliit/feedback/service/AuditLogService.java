package com.sliit.feedback.service;

import com.sliit.feedback.domain.report.AuditLogEntry;
import com.sliit.feedback.repository.AuditLogRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/** Central place for recording staff actions without copying student information. */
@Service
public class AuditLogService {
    private final AuditLogRepository entries;

    /** Creates the audit service with its storage contract. */
    public AuditLogService(AuditLogRepository entries) { this.entries = entries; }

    /** Writes a fixed action code with staff id and time. */
    public AuditLogEntry record(long actorUserId, String actionCode) {
        return entries.save(new AuditLogEntry(0, actorUserId, LocalDateTime.now(), actionCode));
    }
}
