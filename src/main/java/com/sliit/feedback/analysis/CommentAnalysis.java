package com.sliit.feedback.analysis;

import java.util.List;
import java.util.Map;

/** Sentiment and keyword summary with a cautiously scrubbed comment list. */
public record CommentAnalysis(long commentCount, String sentiment, Map<String, Long> keywordFrequency,
                              List<String> anonymizedComments) {
    /** Copies keyword counts and scrubbed comments into immutable collections. */
    public CommentAnalysis {
        keywordFrequency = Map.copyOf(keywordFrequency);
        anonymizedComments = List.copyOf(anonymizedComments);
    }
}
