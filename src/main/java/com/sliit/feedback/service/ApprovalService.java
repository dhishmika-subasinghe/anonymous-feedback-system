package com.sliit.feedback.service;

import com.sliit.feedback.domain.report.AuditLogEntry;
import com.sliit.feedback.domain.report.Report;
import com.sliit.feedback.domain.report.ReportStatus;
import com.sliit.feedback.exception.ValidationException;
import com.sliit.feedback.repository.AuditLogRepository;
import com.sliit.feedback.repository.ReportRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/** Enforces the Dean review states and records staff decisions. */
@Service
public class ApprovalService {
    private final ReportRepository reports;
    private final AuditLogRepository auditLog;
    private final ReportDeliveryService delivery;

    public ApprovalService(ReportRepository reports, AuditLogRepository auditLog, ReportDeliveryService delivery) {
        this.reports = reports;
        this.auditLog = auditLog;
        this.delivery = delivery;
    }

    /** Places a draft or corrected rejected report in the Dean's queue. */
    @Transactional
    public Report submitForApproval(long reportId) {
        Report report = requireReport(reportId);
        if (report.getStatus() != ReportStatus.DRAFT && report.getStatus() != ReportStatus.REJECTED) {
            throw new ValidationException("Only a draft or rejected report can be submitted for approval");
        }
        report.setRejectionComment(null);
        report.setStatus(ReportStatus.PENDING_APPROVAL);
        return reports.save(report);
    }

    /** Approves a report and records which Dean performed the action. */
    @Transactional
    public Report approve(long reportId, long deanUserId) {
        Report report = requirePending(reportId);
        report.setStatus(ReportStatus.APPROVED);
        Report saved = reports.save(report);
        auditLog.save(new AuditLogEntry(0, deanUserId, LocalDateTime.now(), "REPORT_APPROVED"));
        return delivery.deliverApproved(saved.getId());
    }

    /** Rejects a report with a reason that the Administrator can use to revise it. */
    @Transactional
    public Report reject(long reportId, long deanUserId, String comment) {
        if (comment == null || comment.isBlank() || comment.trim().length() > 1000) {
            throw new ValidationException("A rejection comment of 1 to 1000 characters is required");
        }
        Report report = requirePending(reportId);
        report.setStatus(ReportStatus.REJECTED);
        report.setRejectionComment(comment);
        Report saved = reports.save(report);
        auditLog.save(new AuditLogEntry(0, deanUserId, LocalDateTime.now(), "REPORT_REJECTED"));
        return saved;
    }

    private Report requirePending(long id) {
        Report report = requireReport(id);
        if (report.getStatus() != ReportStatus.PENDING_APPROVAL) {
            throw new ValidationException("Only a report awaiting Dean review can be approved or rejected");
        }
        return report;
    }

    private Report requireReport(long id) {
        Report report = reports.findById(id);
        if (report == null) throw new ValidationException("Report was not found");
        return report;
    }
}
