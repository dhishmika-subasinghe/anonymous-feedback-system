package com.sliit.feedback.domain.report;

/** The state of sending an approved report to its lecturer. */
public enum DeliveryStatus {
    /** The report has not yet been sent. */
    PENDING,
    /** The email was sent successfully. */
    SENT,
    /** The last email attempt failed. */
    FAILED,
    /** The system will try to send the email again. */
    RETRYING
}
