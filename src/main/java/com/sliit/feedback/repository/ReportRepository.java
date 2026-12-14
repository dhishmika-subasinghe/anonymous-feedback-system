package com.sliit.feedback.repository;

import com.sliit.feedback.domain.report.Report;

import java.util.List;

/** Storage operations for generated reports and their workflow state. */
public interface ReportRepository extends Repository<Report, Long> {
    /** Lists reports with the requested workflow status.
     * @param status status to match
     * @return matching reports
     */
    List<Report> findByStatus(com.sliit.feedback.domain.report.ReportStatus status);

    /** Finds the report associated with a feedback session.
     * @param sessionId id of the feedback session
     * @return the matching report, or null when none exists
     */
    Report findBySessionId(long sessionId);
}
