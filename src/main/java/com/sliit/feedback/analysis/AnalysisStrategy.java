package com.sliit.feedback.analysis;

/**
 * A replaceable analysis algorithm.
 *
 * @param <I> type of the input data
 * @param <O> type of the calculated result
 */
@FunctionalInterface
public interface AnalysisStrategy<I, O> {

    /** Calculates an analysis result from the supplied input.
     * @param input data to analyze
     * @return calculated result
     */
    O analyze(I input);
}
