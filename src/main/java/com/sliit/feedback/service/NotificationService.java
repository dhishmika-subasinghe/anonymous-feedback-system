package com.sliit.feedback.service;

import java.nio.file.Path;

/** Sends staff-approved report notices through a replaceable notification channel. */
public interface NotificationService {
    /** Sends one message with a generated report attached.
     * @param recipient staff email address
     * @param subject email subject line
     * @param message email body text
     * @param attachment generated report file to attach
     */
    void sendReport(String recipient, String subject, String message, Path attachment);
}
