package com.sliit.feedback.service;

import com.sliit.feedback.analysis.SessionAnalysis;
import com.sliit.feedback.domain.report.Report;
import com.sliit.feedback.domain.report.ReportStatus;
import com.sliit.feedback.repository.ReportRepository;
import com.sliit.feedback.exception.ValidationException;
import com.sliit.feedback.report.PdfReportGenerator;
import com.sliit.feedback.report.ReportStorage;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/** Creates a PDF and queues it for Dean approval when the privacy threshold is met. */
@Service
public class ReportPreparationService {
    private final ReportRepository reports;
    private final PdfReportGenerator generator;
    private final ReportStorage storage;
    private final ApprovalService approvals;

    /** Creates the preparation workflow with PDF, storage, approval, and record services.
     * @param reports repository used to find and save report records
     * @param generator creates the PDF contents
     * @param storage saves the generated PDF
     * @param approvals submits a new report for Dean review
     */
    public ReportPreparationService(ReportRepository reports, PdfReportGenerator generator,
                                    ReportStorage storage, ApprovalService approvals) {
        this.reports = reports;
        this.generator = generator;
        this.storage = storage;
        this.approvals = approvals;
    }

    /** Creates and queues an eligible analysis, or returns without making a PDF.
     * @param analysis aggregate results for a closed session
     * @return the report awaiting approval, an existing report, or null below the minimum response count
     */
    @Transactional
    public Report prepare(SessionAnalysis analysis) {
        if (!analysis.reportReadiness().eligible()) return null;
        Report existing = reports.findBySessionId(analysis.sessionId());
        if (existing != null) return existing;
        byte[] pdf = generator.generate(analysis);
        var path = storage.save(analysis, pdf);
        Report report = new Report(0, analysis.sessionId(), LocalDateTime.now());
        report.setFilePath(path.toString());
        Report saved = reports.save(report);
        return approvals.submitForApproval(saved.getId());
    }

    /** Regenerates a rejected report and returns it to the Dean queue.
     * @param reportId rejected report id
     * @param analysis newly calculated aggregate results
     * @return the report awaiting review
     */
    @Transactional
    public Report regenerateRejected(long reportId, SessionAnalysis analysis) {
        Report report = reports.findById(reportId);
        if (report == null || report.getStatus() != ReportStatus.REJECTED
                || analysis == null || report.getSessionId() != analysis.sessionId()
                || !analysis.reportReadiness().eligible()) {
            throw new ValidationException("Only eligible rejected reports can be regenerated");
        }
        byte[] pdf = generator.generate(analysis);
        report.setFilePath(storage.save(analysis, pdf).toString());
        reports.save(report);
        return approvals.submitForApproval(reportId);
    }

}
