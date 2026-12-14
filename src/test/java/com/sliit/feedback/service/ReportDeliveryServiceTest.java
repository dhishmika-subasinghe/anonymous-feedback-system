package com.sliit.feedback.service;

import com.sliit.feedback.domain.report.DeliveryStatus;
import com.sliit.feedback.domain.report.Report;
import com.sliit.feedback.domain.report.ReportStatus;
import com.sliit.feedback.domain.session.FeedbackSession;
import com.sliit.feedback.exception.ValidationException;
import com.sliit.feedback.repository.ReportRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.ObjectProvider;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ReportDeliveryServiceTest {
    @TempDir Path temporaryDirectory;

    @Test
    void emailsOnlyApprovedReportAndMarksSuccessfulDelivery() throws Exception {
        ReportRepository reports = mock(ReportRepository.class);
        SessionService sessions = mock(SessionService.class);
        ObjectProvider<NotificationService> provider = mock(ObjectProvider.class);
        NotificationService notification = mock(NotificationService.class);
        Report report = report(ReportStatus.APPROVED);
        Path pdf = Files.write(temporaryDirectory.resolve("report.pdf"), new byte[]{1, 2, 3});
        report.setFilePath(pdf.toString());
        when(reports.findById(6L)).thenReturn(report);
        when(reports.save(any())).thenAnswer(call -> call.getArgument(0));
        when(provider.getIfAvailable()).thenReturn(notification);
        when(sessions.getById(10)).thenReturn(session());

        Report result = new ReportDeliveryService(reports, sessions, provider, new RetryPolicy(3)).deliverApproved(6);

        assertEquals(DeliveryStatus.SENT, result.getDeliveryStatus());
        assertEquals(1, result.getDeliveryAttempts());
        verify(notification).sendReport("lic@example.com", "Approved feedback report - EC2943",
                "The Dean has approved the anonymous feedback report. Please find the report attached.", pdf);
    }

    @Test
    void refusesUnapprovedReportsWithoutSending() {
        ReportRepository reports = mock(ReportRepository.class);
        SessionService sessions = mock(SessionService.class);
        ObjectProvider<NotificationService> provider = mock(ObjectProvider.class);
        when(reports.findById(6L)).thenReturn(report(ReportStatus.PENDING_APPROVAL));
        ReportDeliveryService service = new ReportDeliveryService(reports, sessions, provider, new RetryPolicy(3));
        assertThrows(ValidationException.class, () -> service.deliverApproved(6));
        verify(provider, never()).getIfAvailable();
    }

    @Test
    void recordsRetryableFailure() throws Exception {
        ReportRepository reports = mock(ReportRepository.class);
        SessionService sessions = mock(SessionService.class);
        ObjectProvider<NotificationService> provider = mock(ObjectProvider.class);
        NotificationService notification = mock(NotificationService.class);
        Report report = report(ReportStatus.APPROVED);
        Path pdf = Files.write(temporaryDirectory.resolve("failure.pdf"), new byte[]{1});
        report.setFilePath(pdf.toString());
        when(reports.findById(6L)).thenReturn(report);
        when(reports.save(any())).thenAnswer(call -> call.getArgument(0));
        when(provider.getIfAvailable()).thenReturn(notification);
        when(sessions.getById(10)).thenReturn(session());
        org.mockito.Mockito.doThrow(new IllegalStateException("temporary SMTP problem"))
                .when(notification).sendReport(any(), any(), any(), any());

        Report result = new ReportDeliveryService(reports, sessions, provider, new RetryPolicy(3)).deliverApproved(6);
        assertEquals(DeliveryStatus.RETRYING, result.getDeliveryStatus());
        assertEquals(1, result.getDeliveryAttempts());
    }

    private Report report(ReportStatus status) {
        Report report = new Report(6, 10, LocalDateTime.now());
        report.setStatus(status);
        return report;
    }

    private FeedbackSession session() {
        return new FeedbackSession("EC2943", "OOP", "LIC", "lic@example.com", "S1",
                LocalDateTime.now().plusDays(1), LocalDateTime.now().plusDays(2), 20, 5);
    }
}
