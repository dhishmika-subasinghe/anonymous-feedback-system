package com.sliit.feedback.service;

import com.sliit.feedback.domain.report.AuditLogEntry;
import com.sliit.feedback.repository.AuditLogRepository;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AuditLogServiceTest {
    @Test
    void recordsOnlyStaffIdTimeAndFixedActionCode() {
        AuditLogRepository repository = mock(AuditLogRepository.class);
        when(repository.save(argThat(entry -> entry.getActorUserId() == 17
                && entry.getAction().equals("REPORT_APPROVED") && entry.getOccurredAt() != null)))
                .thenAnswer(call -> call.getArgument(0));
        AuditLogEntry result = new AuditLogService(repository).record(17, "REPORT_APPROVED");
        assertEquals("REPORT_APPROVED", result.getAction());
        verify(repository).save(argThat(entry -> entry.getActorUserId() == 17));
    }
}
