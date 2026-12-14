package com.sliit.feedback.service;

import com.sliit.feedback.domain.response.AccessCode;
import com.sliit.feedback.domain.session.FeedbackSession;
import com.sliit.feedback.exception.DuplicateSubmissionException;
import com.sliit.feedback.exception.InvalidAccessCodeException;
import com.sliit.feedback.exception.SessionClosedException;
import com.sliit.feedback.exception.ValidationException;
import com.sliit.feedback.repository.AccessCodeRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HexFormat;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AccessCodeServiceTest {

    @Test
    void generatesUniqueRawCodesButStoresOnlyHashes() {
        AccessCodeRepository repository = mock(AccessCodeRepository.class);
        SessionService sessions = mock(SessionService.class);
        when(sessions.getById(7)).thenReturn(session(false));
        AccessCodeService service = new AccessCodeService(repository, sessions, 10);

        List<String> rawCodes = service.generateBatch(7, 3);

        assertEquals(3, rawCodes.size());
        assertEquals(3, rawCodes.stream().distinct().count());
        ArgumentCaptor<List<AccessCode>> captor = ArgumentCaptor.forClass(List.class);
        verify(repository).saveAll(captor.capture());
        assertEquals(3, captor.getValue().size());
        assertNotEquals(rawCodes.get(0), captor.getValue().get(0).getCodeHash());
        assertEquals(LocalDate.now(), captor.getValue().get(0).getCreatedDate());
    }

    @Test
    void consumesKnownCodeOnceAndRejectsInvalidOrReusedCodes() throws Exception {
        AccessCodeRepository repository = mock(AccessCodeRepository.class);
        SessionService sessions = mock(SessionService.class);
        AccessCodeService service = new AccessCodeService(repository, sessions, 10);
        String rawCode = "synthetic-code-value";
        String hash = HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                .digest(rawCode.getBytes(StandardCharsets.UTF_8)));
        when(repository.findByHash(hash)).thenReturn(new AccessCode(hash, 7, LocalDate.now(), false));
        when(repository.consume(hash, 7)).thenReturn(true);

        service.verifyAndConsume(rawCode, 7);

        verify(repository).consume(hash, 7);
        assertThrows(InvalidAccessCodeException.class, () -> service.verifyAndConsume("unknown", 7));
        when(repository.findByHash(hash)).thenReturn(new AccessCode(hash, 7, LocalDate.now(), true));
        assertThrows(DuplicateSubmissionException.class, () -> service.verifyAndConsume(rawCode, 7));
    }

    @Test
    void refusesClosedSessionsAndOversizedBatches() {
        AccessCodeRepository repository = mock(AccessCodeRepository.class);
        SessionService sessions = mock(SessionService.class);
        AccessCodeService service = new AccessCodeService(repository, sessions, 2);
        when(sessions.getById(7)).thenReturn(session(true));
        assertThrows(SessionClosedException.class, () -> service.generateBatch(7, 1));
        when(sessions.getById(8)).thenReturn(session(false));
        assertThrows(ValidationException.class, () -> service.generateBatch(8, 3));
        verify(repository, org.mockito.Mockito.never()).saveAll(anyList());
    }

    private FeedbackSession session(boolean closed) {
        FeedbackSession session = new FeedbackSession("CODE", "Code test module", "Synthetic Lecturer",
                "codes@example.test", "Code test semester", LocalDateTime.now().plusDays(1),
                LocalDateTime.now().plusDays(2), 20, 5);
        if (closed) { session.open(); session.close(); }
        return session;
    }
}
