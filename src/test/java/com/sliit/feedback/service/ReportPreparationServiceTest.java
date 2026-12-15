package com.sliit.feedback.service;

import com.sliit.feedback.analysis.AnalysisSummary;
import com.sliit.feedback.analysis.FeedbackInsights;
import com.sliit.feedback.analysis.ReportReadiness;
import com.sliit.feedback.analysis.SessionAnalysis;
import com.sliit.feedback.domain.report.Report;
import com.sliit.feedback.domain.report.ReportStatus;
import com.sliit.feedback.repository.ReportRepository;
import com.sliit.feedback.report.PdfReportGenerator;
import com.sliit.feedback.report.ReportStorage;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.OptionalDouble;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import com.sliit.feedback.exception.ValidationException;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ReportPreparationServiceTest {
    @Test
    void createsPdfStoresDraftAndQueuesItForDeanReview() {
        ReportRepository reports = mock(ReportRepository.class);
        PdfReportGenerator generator = mock(PdfReportGenerator.class);
        ReportStorage storage = mock(ReportStorage.class);
        ApprovalService approvals = mock(ApprovalService.class);
        SessionAnalysis analysis = sample(true);
        when(reports.findBySessionId(8)).thenReturn(null);
        when(generator.generate(analysis)).thenReturn(new byte[]{1, 2, 3});
        when(storage.save(eq(analysis), any(byte[].class))).thenReturn(Path.of("reports/sample.pdf"));
        when(reports.save(any())).thenAnswer(call -> {
            Report report = call.getArgument(0);
            report.setId(12);
            return report;
        });
        when(approvals.submitForApproval(12)).thenAnswer(call -> {
            Report report = reports.findById(12L);
            Report pending = report == null ? new Report(12, 8, LocalDateTime.now()) : report;
            pending.setStatus(ReportStatus.PENDING_APPROVAL);
            return pending;
        });

        Report result = new ReportPreparationService(reports, generator, storage, approvals).prepare(analysis);

        assertEquals(ReportStatus.PENDING_APPROVAL, result.getStatus());
        verify(storage).save(eq(analysis), any(byte[].class));
        verify(approvals).submitForApproval(12);
    }

    @Test
    void doesNotCreateReportWhenResponseCountIsTooSmall() {
        ReportRepository reports = mock(ReportRepository.class);
        ReportPreparationService service = new ReportPreparationService(reports, mock(PdfReportGenerator.class),
                mock(ReportStorage.class), mock(ApprovalService.class));
        assertEquals(null, service.prepare(sample(false)));
    }

    @Test
    void regeneratesOnlyMatchingRejectedReports() {
        ReportRepository reports = mock(ReportRepository.class);
        PdfReportGenerator generator = mock(PdfReportGenerator.class);
        ReportStorage storage = mock(ReportStorage.class);
        ApprovalService approvals = mock(ApprovalService.class);
        Report report = new Report(12, 8, LocalDateTime.now());
        report.setStatus(ReportStatus.REJECTED);
        SessionAnalysis analysis = sample(true);
        when(reports.findById(12L)).thenReturn(report);
        when(generator.generate(analysis)).thenReturn(new byte[]{1});
        when(storage.save(eq(analysis), any(byte[].class))).thenReturn(Path.of("reports/revised.pdf"));
        ReportPreparationService service = new ReportPreparationService(reports, generator, storage, approvals);

        service.regenerateRejected(12, analysis);
        assertEquals(Path.of("reports/revised.pdf").toString(), report.getFilePath());
        verify(approvals).submitForApproval(12);
        assertThrows(ValidationException.class, () -> service.regenerateRejected(12, sample(false)));
        report.setStatus(ReportStatus.APPROVED);
        assertThrows(ValidationException.class, () -> service.regenerateRejected(12, analysis));
    }

    private SessionAnalysis sample(boolean eligible) {
        return new SessionAnalysis(8, "EC2943", "OOP", "LIC", "S1", LocalDateTime.now(),
                new AnalysisSummary(eligible ? 6 : 2, 20, eligible ? 30 : 10, OptionalDouble.empty(), Map.of()),
                List.of(), new FeedbackInsights(List.of(), List.of()),
                new ReportReadiness(eligible, eligible ? 6 : 2, 5, "test"));
    }
}


