package com.sliit.feedback.analysis;

import java.util.List;
import java.util.Map;

/**
 * Sentiment and keyword summary with a cautiously scrubbed comment list.
 *
 * @param commentCount number of free-text answers analyzed
 * @param sentiment simple word-list sentiment label
 * @param keywordFrequency frequency of selected words
 * @param anonymizedComments comments after common identifier patterns are masked
 */
public record CommentAnalysis(long commentCount, String sentiment, Map<String, Long> keywordFrequency,
                              List<String> anonymizedComments) {
    /** Copies keyword counts and scrubbed comments into immutable collections. */
    public CommentAnalysis {
        keywordFrequency = Map.copyOf(keywordFrequency);
        anonymizedComments = List.copyOf(anonymizedComments);
    }
}
