package com.sliit.feedback.service;

import com.sliit.feedback.domain.report.DeliveryStatus;
import com.sliit.feedback.domain.report.Report;
import com.sliit.feedback.domain.report.ReportStatus;
import com.sliit.feedback.exception.ValidationException;
import com.sliit.feedback.repository.ReportRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.file.Files;
import java.nio.file.Path;

/** Sends only Dean-approved reports and retries temporary delivery failures. */
@Service
public class ReportDeliveryService {
    private static final Logger log = LoggerFactory.getLogger(ReportDeliveryService.class);
    private final ReportRepository reports;
    private final SessionService sessions;
    private final ObjectProvider<NotificationService> notifications;
    private final RetryPolicy retryPolicy;

    /** Creates the delivery service with report storage, session lookup, and optional mail.
     * @param reports repository used to load and save report delivery state
     * @param sessions service used to find the lecturer email for a report
     * @param notifications optional email service, absent when SMTP is not configured
     * @param retryPolicy decides whether a failed delivery should be retried
     */
    public ReportDeliveryService(ReportRepository reports, SessionService sessions,
                                 ObjectProvider<NotificationService> notifications, RetryPolicy retryPolicy) {
        this.reports = reports;
        this.sessions = sessions;
        this.notifications = notifications;
        this.retryPolicy = retryPolicy;
    }

    /** Sends a report only when its approval state is APPROVED.
     * @param reportId id of the report to deliver
     * @return the report with its latest delivery state
     * @throws ValidationException when the report is missing or not approved
     */
    @Transactional
    public Report deliverApproved(long reportId) {
        Report report = reports.findById(reportId);
        if (report == null) throw new ValidationException("Report was not found");
        if (report.getStatus() != ReportStatus.APPROVED) {
            throw new ValidationException("A report must be approved by the Dean before it can be emailed");
        }
        if (report.getDeliveryStatus() == DeliveryStatus.SENT) return report;
        NotificationService notification = notifications.getIfAvailable();
        if (notification == null) {
            report.setDeliveryStatus(DeliveryStatus.FAILED);
            reports.save(report);
            log.warn("Approved report {} is not sent: SMTP is not configured. Configure Mailtrap and retry.", reportId);
            return report;
        }
        report.recordDeliveryAttempt();
        try {
            var session = sessions.getById(report.getSessionId());
            Path pdf = Path.of(report.getFilePath());
            if (!Files.isRegularFile(pdf)) throw new IllegalStateException("Report PDF file is missing");
            notification.sendReport(session.getLecturerEmail(), "Approved feedback report - " + session.getModuleCode(),
                    "The Dean has approved the anonymous feedback report. Please find the report attached.", pdf);
            report.setDeliveryStatus(DeliveryStatus.SENT);
        } catch (RuntimeException exception) {
            report.setDeliveryStatus(retryPolicy.canRetry(report) ? DeliveryStatus.RETRYING : DeliveryStatus.FAILED);
            log.error("Email delivery attempt failed for report {}: {}", reportId, exception.getMessage());
        }
        return reports.save(report);
    }

    /** Retries approved reports whose previous delivery needs another attempt. */
    @Scheduled(fixedDelayString = "${feedback.mail.retry.delay-ms}")
    public void retryPendingDeliveries() {
        for (Report report : reports.findAll()) {
            if (report.getStatus() == ReportStatus.APPROVED && report.getDeliveryStatus() == DeliveryStatus.RETRYING
                    && retryPolicy.canRetry(report)) deliverApproved(report.getId());
        }
    }
}
