package com.sliit.feedback.analysis;

import com.sliit.feedback.domain.session.FeedbackSession;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MinResponseCheckerTest {
    private final FeedbackSession session = new FeedbackSession("EC2943", "OOP", "Lecturer", "lic@example.com",
            "S1", LocalDateTime.now().plusDays(1), LocalDateTime.now().plusDays(2), 20, 3);

    @Test
    void usesTheStricterOfSystemAndSessionThresholds() {
        MinResponseChecker checker = new MinResponseChecker(5);
        assertFalse(checker.check(session, 4).eligible());
        assertTrue(checker.check(session, 5).eligible());
    }

    @Test
    void rejectsInvalidValuesAndMissingSession() {
        assertThrows(IllegalArgumentException.class, () -> new MinResponseChecker(0));
        MinResponseChecker checker = new MinResponseChecker(5);
        assertThrows(IllegalArgumentException.class, () -> checker.check(session, -1));
        assertThrows(IllegalArgumentException.class, () -> checker.check(null, 0));
    }
}
