package com.sliit.feedback.service;

import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.io.File;
import java.nio.file.Path;

/** SMTP implementation of the notification interface; created only when SMTP is configured. */
@Service
@ConditionalOnProperty(prefix = "spring.mail", name = "host")
public class EmailService implements NotificationService {
    private final JavaMailSender mailSender;
    private final String from;

    /** Creates the SMTP sender with the configured JavaMail sender and from address.
     * @param mailSender configured mail transport
     * @param from sender email address
     */
    public EmailService(JavaMailSender mailSender, @Value("${feedback.mail.from:${spring.mail.username:}}") String from) {
        this.mailSender = mailSender;
        this.from = from;
    }

    /** Sends a report attachment to the supplied LIC email address. */
    @Override
    public void sendReport(String recipient, String subject, String message, Path attachment) {
        try {
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");
            if (from != null && !from.isBlank()) helper.setFrom(from);
            helper.setTo(recipient);
            helper.setSubject(subject);
            helper.setText(message, false);
            helper.addAttachment(attachment.getFileName().toString(), new File(attachment.toString()));
            mailSender.send(mimeMessage);
        } catch (Exception exception) {
            throw new IllegalStateException("Could not send approved report email", exception);
        }
    }
}
