package com.sliit.feedback.analysis;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

/** Counts common words and estimates sentiment without an external AI service. */
@Service
public class CommentAnalyzer {
    private static final Pattern EMAIL = Pattern.compile("(?i)\\b[\\w.%+-]+@[\\w.-]+\\.[A-Z]{2,}\\b");
    private static final Pattern PHONE = Pattern.compile("(?<!\\w)(?:\\+?\\d[\\d ()-]{7,}\\d)(?!\\w)");
    private static final Pattern STUDENT_ID = Pattern.compile("(?i)\\b(?:[A-Z]{1,3}\\d{5,10}|\\d{8,12})\\b");
    private static final Pattern NAMED_INTRO = Pattern.compile("(?i)\\b(?:my name is|i am|i'm)\\s+[\\p{L}'-]+(?:\\s+[\\p{L}'-]+){0,2}");
    private static final Pattern WORD = Pattern.compile("[\\p{L}]{3,}");
    private final Set<String> positive;
    private final Set<String> negative;

    /** Creates the analyzer with comma-separated sentiment word lists from configuration.
     * @param positiveWords comma-separated positive terms
     * @param negativeWords comma-separated negative terms
     */
    public CommentAnalyzer(@Value("${feedback.analysis.positive-words}") String positiveWords,
                           @Value("${feedback.analysis.negative-words}") String negativeWords) {
        this.positive = words(positiveWords);
        this.negative = words(negativeWords);
    }

    /** Makes anonymized comments and counts sentiment-bearing words and frequent terms.
     * @param comments free-text comments to analyze
     * @return anonymized comments and their summary
     */
    public CommentAnalysis analyze(List<String> comments) {
        List<String> safeComments = new ArrayList<>();
        Map<String, Long> frequencies = new LinkedHashMap<>();
        long positiveCount = 0;
        long negativeCount = 0;
        if (comments != null) {
            for (String comment : comments) {
                if (comment == null || comment.isBlank()) continue;
                String safe = scrub(comment).trim().replaceAll("\\s+", " ");
                if (safe.isBlank()) continue;
                safeComments.add(safe);
                var matcher = WORD.matcher(safe.toLowerCase(Locale.ROOT));
                while (matcher.find()) {
                    String word = matcher.group();
                    if (positive.contains(word)) positiveCount++;
                    if (negative.contains(word)) negativeCount++;
                    if (!positive.contains(word) && !negative.contains(word)) frequencies.merge(word, 1L, Long::sum);
                }
            }
        }
        Map<String, Long> topWords = new LinkedHashMap<>();
        frequencies.entrySet().stream().sorted(Map.Entry.<String, Long>comparingByValue(Comparator.reverseOrder())
                .thenComparing(Map.Entry.comparingByKey())).limit(20)
                .forEach(entry -> topWords.put(entry.getKey(), entry.getValue()));
        String sentiment = positiveCount > negativeCount ? "POSITIVE"
                : negativeCount > positiveCount ? "NEGATIVE" : "NEUTRAL";
        return new CommentAnalysis(safeComments.size(), sentiment, topWords, safeComments);
    }

    private String scrub(String comment) {
        String safe = EMAIL.matcher(comment).replaceAll("[email removed]");
        safe = STUDENT_ID.matcher(safe).replaceAll("[student id removed]");
        safe = PHONE.matcher(safe).replaceAll("[phone removed]");
        return NAMED_INTRO.matcher(safe).replaceAll("[personal name removed]");
    }

    private Set<String> words(String value) {
        if (value == null || value.isBlank()) return Set.of();
        return java.util.Arrays.stream(value.split(","))
                .map(word -> word.trim().toLowerCase(Locale.ROOT)).filter(word -> !word.isBlank())
                .collect(java.util.stream.Collectors.toUnmodifiableSet());
    }
}
