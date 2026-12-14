package com.sliit.feedback.repository;

import com.sliit.feedback.domain.report.Report;

import java.util.List;

/** Storage operations for generated reports and their workflow state. */
public interface ReportRepository extends Repository<Report, Long> {
    /** Lists reports waiting for Dean review. */
    List<Report> findByStatus(com.sliit.feedback.domain.report.ReportStatus status);

    /** Finds the report associated with a feedback session. */
    Report findBySessionId(long sessionId);
}
