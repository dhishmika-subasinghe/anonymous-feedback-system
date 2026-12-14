package com.sliit.feedback.domain.report;

import com.sliit.feedback.exception.ValidationException;

import java.time.LocalDateTime;

/** A generated, aggregate feedback report for one session. */
public class Report {

    private long id;
    private final long sessionId;
    private final LocalDateTime createdAt;
    private ReportStatus status = ReportStatus.DRAFT;
    private DeliveryStatus deliveryStatus = DeliveryStatus.PENDING;
    private String filePath;
    private String rejectionComment;
    private int deliveryAttempts;

    /**
     * Creates a draft report record.
     *
     * @param id saved report id, or 0 before saving
     * @param sessionId session summarized by the report
     * @param createdAt report record creation time
     */
    public Report(long id, long sessionId, LocalDateTime createdAt) {
        setId(id);
        if (sessionId < 1) {
            throw new ValidationException("Session id must be positive");
        }
        if (createdAt == null) {
            throw new ValidationException("Report creation time is required");
        }
        this.sessionId = sessionId;
        this.createdAt = createdAt;
    }

    /** Gets the saved report id.
     * @return the report id, or 0 before saving
     */
    public long getId() {
        return id;
    }

    /** Sets a non-negative saved report id.
     * @param id saved report id
     * @throws ValidationException when the id is negative
     */
    public void setId(long id) {
        if (id < 0) {
            throw new ValidationException("Report id cannot be negative");
        }
        this.id = id;
    }

    /** Gets the session summarized by this report.
     * @return the session id
     */
    public long getSessionId() {
        return sessionId;
    }

    /** Gets when this report record was created.
     * @return the creation time
     */
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    /** Gets the current Dean-approval state.
     * @return the report status
     */
    public ReportStatus getStatus() {
        return status;
    }

    /** Sets the approval state; workflow rules belong to ApprovalService.
     * @param status new report status
     * @throws ValidationException when the status is null
     */
    public void setStatus(ReportStatus status) {
        if (status == null) {
            throw new ValidationException("Report status is required");
        }
        this.status = status;
    }

    /** Gets the current email-delivery state.
     * @return the delivery status
     */
    public DeliveryStatus getDeliveryStatus() {
        return deliveryStatus;
    }

    /** Sets the email-delivery state.
     * @param deliveryStatus new delivery status
     * @throws ValidationException when the status is null
     */
    public void setDeliveryStatus(DeliveryStatus deliveryStatus) {
        if (deliveryStatus == null) {
            throw new ValidationException("Delivery status is required");
        }
        this.deliveryStatus = deliveryStatus;
    }

    /** Gets the saved report file location.
     * @return the file location, or null until a PDF is generated
     */
    public String getFilePath() {
        return filePath;
    }

    /** Sets the generated report's non-empty file location.
     * @param filePath path to the generated PDF
     * @throws ValidationException when the path is null or blank
     */
    public void setFilePath(String filePath) {
        if (filePath == null || filePath.trim().isEmpty()) {
            throw new ValidationException("Report file path must not be empty");
        }
        this.filePath = filePath.trim();
    }

    /** Gets the Dean's explanation when the report was rejected.
     * @return the rejection comment, or null when not rejected
     */
    public String getRejectionComment() { return rejectionComment; }

    /** Sets a short explanation that administrators can use to revise the report.
     * @param rejectionComment explanation from the Dean, or null to clear it
     * @throws ValidationException when the comment is longer than 1000 characters
     */
    public void setRejectionComment(String rejectionComment) {
        if (rejectionComment != null && rejectionComment.trim().length() > 1000) {
            throw new ValidationException("Rejection comment must be at most 1000 characters");
        }
        this.rejectionComment = rejectionComment == null || rejectionComment.isBlank() ? null : rejectionComment.trim();
    }

    /** Gets the number of delivery attempts made so far.
     * @return the attempt count
     */
    public int getDeliveryAttempts() { return deliveryAttempts; }

    /** Counts one attempt before a delivery result is saved. */
    public void recordDeliveryAttempt() { deliveryAttempts++; }

    /** Restores the attempt count from storage.
     * @param attempts saved delivery attempt count
     * @throws ValidationException when the count is negative
     */
    public void setDeliveryAttempts(int attempts) {
        if (attempts < 0) throw new ValidationException("Delivery attempts cannot be negative");
        this.deliveryAttempts = attempts;
    }
}
