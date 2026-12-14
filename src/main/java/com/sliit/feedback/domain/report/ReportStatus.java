package com.sliit.feedback.domain.report;

/** The approval state of a generated feedback report. */
public enum ReportStatus {
    /** The report has been created but is not ready for Dean review. */
    DRAFT,
    /** The report is waiting for Dean review. */
    PENDING_APPROVAL,
    /** The Dean approved the report. */
    APPROVED,
    /** The Dean rejected the report and it must be corrected. */
    REJECTED
}
