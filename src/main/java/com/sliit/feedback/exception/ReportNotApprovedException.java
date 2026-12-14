package com.sliit.feedback.exception;

/** Thrown when a report is sent before it has been approved by the Dean. */
public class ReportNotApprovedException extends RuntimeException {

    /** Creates an error explaining that approval is required before delivery. */
    public ReportNotApprovedException() {
        super("The report must be approved before it can be sent.");
    }
}
