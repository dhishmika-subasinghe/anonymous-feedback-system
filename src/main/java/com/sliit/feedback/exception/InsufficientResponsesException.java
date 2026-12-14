package com.sliit.feedback.exception;

/** Thrown when a session has too few responses to create a report. */
public class InsufficientResponsesException extends RuntimeException {

    /** Minimum response count needed before report creation. */
    private final int requiredResponses;
    /** Response count received when report creation was attempted. */
    private final int actualResponses;

    /**
     * Creates an error containing the minimum and actual response counts.
     *
     * @param requiredResponses minimum number needed to create a report
     * @param actualResponses   number received so far
     */
    public InsufficientResponsesException(int requiredResponses, int actualResponses) {
        super("At least " + requiredResponses + " responses are required, but only "
                + actualResponses + " were received.");
        if (requiredResponses < 1 || actualResponses < 0 || actualResponses >= requiredResponses) {
            throw new IllegalArgumentException("Response counts are outside their valid range");
        }
        this.requiredResponses = requiredResponses;
        this.actualResponses = actualResponses;
    }

    /** Returns the minimum response count required to create the report.
     * @return minimum response count
     */
    public int getRequiredResponses() {
        return requiredResponses;
    }

    /** Returns the response count currently available.
     * @return actual response count
     */
    public int getActualResponses() {
        return actualResponses;
    }
}
