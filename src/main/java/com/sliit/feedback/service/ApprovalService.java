package com.sliit.feedback.service;

import com.sliit.feedback.domain.report.Report;
import com.sliit.feedback.domain.report.ReportStatus;
import com.sliit.feedback.exception.ValidationException;
import com.sliit.feedback.repository.ReportRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Enforces the Dean review states and records staff decisions. */
@Service
public class ApprovalService {
    private final ReportRepository reports;
    private final AuditLogService auditLog;
    private final ReportDeliveryService delivery;

    /** Creates the approval workflow with storage, audit, and delivery services.
     * @param reports repository used to save reports and load their states
     * @param auditLog service that records Dean decisions
     * @param delivery service that sends approved reports
     */
    public ApprovalService(ReportRepository reports, AuditLogService auditLog, ReportDeliveryService delivery) {
        this.reports = reports;
        this.auditLog = auditLog;
        this.delivery = delivery;
    }

    /** Places a new or corrected report in the Dean queue.
     * @param reportId id of the report to submit
     * @return the saved report in the pending-approval state
     * @throws ValidationException when the report is missing or cannot be submitted
     */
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

    /** Approves a pending report and starts its email delivery.
     * @param reportId id of the report to approve
     * @param deanUserId id of the Dean who approved the report
     * @return the report after its delivery attempt
     * @throws ValidationException when the report is missing or not pending approval
     */
    @Transactional
    public Report approve(long reportId, long deanUserId) {
        Report report = requirePending(reportId);
        report.setStatus(ReportStatus.APPROVED);
        Report saved = reports.save(report);
        auditLog.record(deanUserId, "REPORT_APPROVED");
        return delivery.deliverApproved(saved.getId());
    }

    /** Rejects a pending report with a required note for the Administrator.
     * @param reportId id of the report to reject
     * @param deanUserId id of the Dean who rejected the report
     * @param comment explanation for the rejection
     * @return the saved rejected report
     * @throws ValidationException when the note is blank or too long, or the report is not pending
     */
    @Transactional
    public Report reject(long reportId, long deanUserId, String comment) {
        if (comment == null || comment.isBlank() || comment.trim().length() > 1000) {
            throw new ValidationException("A rejection comment of 1 to 1000 characters is required");
        }
        Report report = requirePending(reportId);
        report.setStatus(ReportStatus.REJECTED);
        report.setRejectionComment(comment);
        Report saved = reports.save(report);
        auditLog.record(deanUserId, "REPORT_REJECTED");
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
