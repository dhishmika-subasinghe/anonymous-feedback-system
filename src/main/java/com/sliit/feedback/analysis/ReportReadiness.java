package com.sliit.feedback.analysis;

/** Whether a closed session has enough responses to safely create a report. */
public record ReportReadiness(boolean eligible, long responseCount, int requiredResponses, String message) { }
