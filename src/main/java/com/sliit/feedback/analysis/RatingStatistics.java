package com.sliit.feedback.analysis;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Immutable summary of a set of 1-to-5 ratings.
 *
 * @param count number of ratings
 * @param mean arithmetic average
 * @param median middle value
 * @param modes most frequent values
 * @param standardDeviation population standard deviation
 * @param distribution count for each rating value
 */
public record RatingStatistics(long count, double mean, double median, List<Integer> modes,
                               double standardDeviation, Map<Integer, Long> distribution) {
    /** Copies collections so analysis results cannot be changed by callers. */
    public RatingStatistics {
        modes = List.copyOf(modes);
        distribution = Collections.unmodifiableMap(new LinkedHashMap<>(distribution));
    }
}
