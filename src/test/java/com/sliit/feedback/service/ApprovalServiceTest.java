package com.sliit.feedback.service;

import com.sliit.feedback.domain.report.AuditLogEntry;
import com.sliit.feedback.domain.report.Report;
import com.sliit.feedback.domain.report.ReportStatus;
import com.sliit.feedback.exception.ValidationException;
import com.sliit.feedback.repository.AuditLogRepository;
import com.sliit.feedback.repository.ReportRepository;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ApprovalServiceTest {
    private final ReportRepository reports = mock(ReportRepository.class);
    private final AuditLogRepository audit = mock(AuditLogRepository.class);
    private final ReportDeliveryService delivery = mock(ReportDeliveryService.class);
    private final ApprovalService service = new ApprovalService(reports, audit, delivery);

    @Test
    void acceptsDraftThenApprovesAndAuditsDeanDecision() {
        Report report = report(ReportStatus.DRAFT);
        when(reports.findById(5L)).thenReturn(report);
        when(reports.save(any())).thenAnswer(call -> call.getArgument(0));
        when(delivery.deliverApproved(5L)).thenAnswer(call -> report);
        assertEquals(ReportStatus.PENDING_APPROVAL, service.submitForApproval(5).getStatus());
        assertEquals(ReportStatus.APPROVED, service.approve(5, 12).getStatus());
        verify(audit).save(any(AuditLogEntry.class));
    }

    @Test
    void rejectionKeepsCommentForAdministratorAndRequiresAReason() {
        when(reports.findById(5L)).thenReturn(report(ReportStatus.PENDING_APPROVAL));
        when(reports.save(any())).thenAnswer(call -> call.getArgument(0));
        Report rejected = service.reject(5, 12, "Please check the workload section");
        assertEquals(ReportStatus.REJECTED, rejected.getStatus());
        assertEquals("Please check the workload section", rejected.getRejectionComment());
        verify(audit).save(any(AuditLogEntry.class));
        assertThrows(ValidationException.class, () -> service.reject(5, 12, " "));
    }

    @Test
    void refusesApprovalFromWrongStateAndCannotResubmitPendingReport() {
        when(reports.findById(5L)).thenReturn(report(ReportStatus.DRAFT));
        assertThrows(ValidationException.class, () -> service.approve(5, 12));
        when(reports.findById(5L)).thenReturn(report(ReportStatus.PENDING_APPROVAL));
        assertThrows(ValidationException.class, () -> service.submitForApproval(5));
    }

    private Report report(ReportStatus status) {
        Report report = new Report(5, 9, LocalDateTime.now());
        report.setStatus(status);
        return report;
    }
}
