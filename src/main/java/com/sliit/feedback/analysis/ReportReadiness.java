package com.sliit.feedback.analysis;

/**
 * Whether a closed session has enough responses to safely create a report.
 *
 * @param eligible whether report generation is permitted
 * @param responseCount number of responses received
 * @param requiredResponses minimum count required for a report
 * @param message short explanation of the readiness result
 */
public record ReportReadiness(boolean eligible, long responseCount, int requiredResponses, String message) { }
