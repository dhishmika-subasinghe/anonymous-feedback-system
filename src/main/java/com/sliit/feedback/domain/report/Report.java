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

    /** @return saved report id, or 0 before saving */
    public long getId() {
        return id;
    }

    /** Sets a non-negative saved report id. */
    public void setId(long id) {
        if (id < 0) {
            throw new ValidationException("Report id cannot be negative");
        }
        this.id = id;
    }

    /** @return the session summarized by this report */
    public long getSessionId() {
        return sessionId;
    }

    /** @return when this report record was created */
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    /** @return current Dean-approval state */
    public ReportStatus getStatus() {
        return status;
    }

    /** Sets the approval state; workflow rules belong to ApprovalService. */
    public void setStatus(ReportStatus status) {
        if (status == null) {
            throw new ValidationException("Report status is required");
        }
        this.status = status;
    }

    /** @return current email-delivery state */
    public DeliveryStatus getDeliveryStatus() {
        return deliveryStatus;
    }

    /** Sets the email-delivery state. */
    public void setDeliveryStatus(DeliveryStatus deliveryStatus) {
        if (deliveryStatus == null) {
            throw new ValidationException("Delivery status is required");
        }
        this.deliveryStatus = deliveryStatus;
    }

    /** @return saved report file location, or null until a PDF is generated */
    public String getFilePath() {
        return filePath;
    }

    /** Sets the generated report's non-empty file location. */
    public void setFilePath(String filePath) {
        if (filePath == null || filePath.trim().isEmpty()) {
            throw new ValidationException("Report file path must not be empty");
        }
        this.filePath = filePath.trim();
    }

    /** @return Dean's explanation when rejected, or null when not rejected */
    public String getRejectionComment() { return rejectionComment; }

    /** Sets a short explanation that administrators can use to revise the report. */
    public void setRejectionComment(String rejectionComment) {
        if (rejectionComment != null && rejectionComment.trim().length() > 1000) {
            throw new ValidationException("Rejection comment must be at most 1000 characters");
        }
        this.rejectionComment = rejectionComment == null || rejectionComment.isBlank() ? null : rejectionComment.trim();
    }

    /** @return number of delivery attempts made so far */
    public int getDeliveryAttempts() { return deliveryAttempts; }

    /** Counts one attempt before a delivery result is saved. */
    public void recordDeliveryAttempt() { deliveryAttempts++; }

    /** Restores the attempt count from storage. */
    public void setDeliveryAttempts(int attempts) {
        if (attempts < 0) throw new ValidationException("Delivery attempts cannot be negative");
        this.deliveryAttempts = attempts;
    }
}
