package com.sliit.feedback.analysis;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CommentAnalyzerTest {
    private final CommentAnalyzer analyzer = new CommentAnalyzer("helpful,clear,good", "confusing,poor");

    @Test
    void summarizesWordsAndRedactsObviousIdentifiersBeforeReturningComments() {
        CommentAnalysis result = analyzer.analyze(List.of(
                "My name is Alex Perera, contact alex@example.com, student ID AB123456. Clear and helpful lectures.",
                "The module is confusing and confusing"));

        assertEquals(2, result.commentCount());
        assertEquals("NEUTRAL", result.sentiment());
        assertEquals(1L, result.keywordFrequency().get("lectures"));
        String comments = String.join(" ", result.anonymizedComments());
        assertFalse(comments.contains("alex@example.com"));
        assertFalse(comments.contains("AB123456"));
        assertFalse(comments.contains("Alex Perera"));
        assertTrue(comments.contains("[email removed]"));
    }

    @Test
    void handlesNoCommentsAsNeutral() {
        CommentAnalysis result = analyzer.analyze(List.of("", "  "));
        assertEquals(0, result.commentCount());
        assertEquals("NEUTRAL", result.sentiment());
        assertTrue(result.keywordFrequency().isEmpty());
    }
}
