package com.sliit.feedback.service;

import com.sliit.feedback.domain.response.AccessCode;
import com.sliit.feedback.domain.session.FeedbackSession;
import com.sliit.feedback.domain.session.SessionStatus;
import com.sliit.feedback.exception.DuplicateSubmissionException;
import com.sliit.feedback.exception.InvalidAccessCodeException;
import com.sliit.feedback.exception.SessionClosedException;
import com.sliit.feedback.exception.ValidationException;
import com.sliit.feedback.repository.AccessCodeRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HexFormat;
import java.util.List;

/** Generates one-use codes, stores only their hashes, and atomically consumes valid codes. */
@Service
public class AccessCodeService {
    private final AccessCodeRepository accessCodes;
    private final SessionService sessions;
    private final SecureRandom random = new SecureRandom();
    private final int maxBatchSize;

    /**
     * Creates the service with repositories and a configurable batch limit.
     * @param accessCodes storage for one-way access-code hashes
     * @param sessions lookup service for feedback sessions
     * @param maxBatchSize maximum codes allowed in one request
     */
    public AccessCodeService(AccessCodeRepository accessCodes, SessionService sessions,
                             @Value("${feedback.access-codes.max-batch:1000}") int maxBatchSize) {
        this.accessCodes = accessCodes;
        this.sessions = sessions;
        this.maxBatchSize = maxBatchSize;
    }

    /**
     * Creates unique raw codes for one session; only their hashes are persisted.
     * @param sessionId session the codes permit
     * @param count number of codes to create
     * @return raw codes for one-time display/download by the Administrator
     */
    public List<String> generateBatch(long sessionId, int count) {
        FeedbackSession session = sessions.getById(sessionId);
        if (session.getStatus() == SessionStatus.CLOSED) throw new SessionClosedException();
        if (count < 1 || count > maxBatchSize) {
            throw new ValidationException("Code batch size must be between 1 and " + maxBatchSize);
        }
        List<String> plainCodes = new ArrayList<>(count);
        List<AccessCode> records = new ArrayList<>(count);
        for (int index = 0; index < count; index++) {
            String plainCode = Base64.getUrlEncoder().withoutPadding().encodeToString(randomBytes(32));
            plainCodes.add(plainCode);
            records.add(new AccessCode(hash(plainCode), sessionId, LocalDate.now(), false));
        }
        accessCodes.saveAll(records);
        return List.copyOf(plainCodes);
    }

    /**
     * Validates the code's session and consumes it once, without returning its hash.
     * @param plainCode raw code supplied with a submission
     * @param sessionId session being submitted to
     */
    public void verifyAndConsume(String plainCode, long sessionId) {
        if (plainCode == null || plainCode.isBlank()) throw new InvalidAccessCodeException();
        String codeHash = hash(plainCode.trim());
        AccessCode record = accessCodes.findByHash(codeHash);
        if (record == null || record.getSessionId() != sessionId) throw new InvalidAccessCodeException();
        if (record.isUsed()) throw new DuplicateSubmissionException();
        if (!accessCodes.consume(codeHash, sessionId)) throw new DuplicateSubmissionException();
    }

    /**
     * Returns the number of unused codes for the session.
     * @param sessionId session to count
     * @return number of codes not yet consumed
     */
    public long countUnused(long sessionId) { return accessCodes.countUnusedBySession(sessionId); }

    /**
     * Checks a code for a link page without consuming it.
     * @param plainCode raw code to check
     * @param sessionId session the code must belong to
     * @return true when the code exists, matches the session, and is unused
     */
    public boolean isUsable(String plainCode, long sessionId) {
        if (plainCode == null || plainCode.isBlank()) return false;
        AccessCode record = accessCodes.findByHash(hash(plainCode.trim()));
        return record != null && record.getSessionId() == sessionId && !record.isUsed();
    }

    private byte[] randomBytes(int length) {
        byte[] bytes = new byte[length];
        random.nextBytes(bytes);
        return bytes;
    }

    private String hash(String value) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is unavailable", exception);
        }
    }
}
