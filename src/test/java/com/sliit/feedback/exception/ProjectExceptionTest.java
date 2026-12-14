package com.sliit.feedback.exception;

import com.sliit.feedback.domain.report.DeliveryStatus;
import com.sliit.feedback.domain.report.ReportStatus;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ProjectExceptionTest {

    @Test
    void reportAndDeliveryStatusesContainTheExpectedStates() {
        assertEquals(4, ReportStatus.values().length);
        assertEquals(4, DeliveryStatus.values().length);
        assertEquals(ReportStatus.PENDING_APPROVAL, ReportStatus.valueOf("PENDING_APPROVAL"));
        assertEquals(DeliveryStatus.RETRYING, DeliveryStatus.valueOf("RETRYING"));
    }

    @Test
    void privacySensitiveErrorsUseGenericMessages() {
        assertEquals("This access code has already been used.",
                new DuplicateSubmissionException().getMessage());
        assertEquals("The access code is invalid or expired.",
                new InvalidAccessCodeException().getMessage());
    }

    @Test
    void sessionAndReportErrorsExplainTheBlockedAction() {
        assertEquals("This feedback session is closed.", new SessionClosedException().getMessage());
        assertEquals("The report must be approved before it can be sent.",
                new ReportNotApprovedException().getMessage());
    }

    @Test
    void insufficientResponsesRetainsBothCounts() {
        InsufficientResponsesException exception = new InsufficientResponsesException(10, 4);

        assertEquals(10, exception.getRequiredResponses());
        assertEquals(4, exception.getActualResponses());
    }

    @Test
    void insufficientResponsesRejectsImpossibleCounts() {
        assertThrows(IllegalArgumentException.class,
                () -> new InsufficientResponsesException(0, 0));
        assertThrows(IllegalArgumentException.class,
                () -> new InsufficientResponsesException(3, -1));
        assertThrows(IllegalArgumentException.class,
                () -> new InsufficientResponsesException(3, 3));
    }
}
