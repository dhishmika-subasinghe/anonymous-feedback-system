package com.sliit.feedback.domain.report;

import com.sliit.feedback.exception.ValidationException;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ReportAndAuditLogTest {

    @Test
    void reportStartsAsDraftWithPendingDelivery() {
        Report report = new Report(0, 7, LocalDateTime.of(2026, 12, 14, 10, 0));

        assertEquals(ReportStatus.DRAFT, report.getStatus());
        assertEquals(DeliveryStatus.PENDING, report.getDeliveryStatus());
        assertEquals(7, report.getSessionId());
    }

    @Test
    void reportStoresValidatedWorkflowStateAndFilePath() {
        Report report = new Report(1, 7, LocalDateTime.of(2026, 12, 14, 10, 0));
        report.setStatus(ReportStatus.APPROVED);
        report.setDeliveryStatus(DeliveryStatus.SENT);
        report.setFilePath(" reports/EC2943.pdf ");

        assertEquals(ReportStatus.APPROVED, report.getStatus());
        assertEquals(DeliveryStatus.SENT, report.getDeliveryStatus());
        assertEquals("reports/EC2943.pdf", report.getFilePath());
    }

    @Test
    void auditEntryRecordsStaffActionWithSafeSummary() {
        AuditLogEntry entry = new AuditLogEntry(0, 4,
                LocalDateTime.of(2026, 12, 14, 11, 0), " REPORT_APPROVED ", "Approved aggregate report");

        assertEquals(4, entry.getActorUserId());
        assertEquals("REPORT_APPROVED", entry.getAction());
        assertEquals("Approved aggregate report", entry.getDetails());
    }

    @Test
    void reportAndAuditEntryRejectInvalidValues() {
        assertThrows(ValidationException.class,
                () -> new Report(0, 0, LocalDateTime.of(2026, 12, 14, 10, 0)));
        assertThrows(ValidationException.class,
                () -> new AuditLogEntry(0, 0, LocalDateTime.of(2026, 12, 14, 11, 0), "APPROVE", ""));
        assertThrows(ValidationException.class,
                () -> new AuditLogEntry(0, 4, LocalDateTime.of(2026, 12, 14, 11, 0), " ", ""));
    }
}
