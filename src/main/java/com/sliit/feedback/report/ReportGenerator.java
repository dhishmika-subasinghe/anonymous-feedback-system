package com.sliit.feedback.report;

/**
 * Creates a report artifact from report data.
 *
 * @param <I> type of the input report data
 * @param <O> type of the generated artifact, such as a file path or byte array
 */
@FunctionalInterface
public interface ReportGenerator<I, O> {

    /** Generates the report artifact. */
    O generate(I input);
}
