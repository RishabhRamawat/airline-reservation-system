package com.airline.reservation.service;

/**
 * Service contract for dispatching transactional and notification emails.
 */
public interface EmailService {

    void sendEmail(String toEmail, String subject, String content, boolean isHtml);

    void sendWelcomeEmail(String toEmail, String recipientName);

    void sendNotificationEmail(String toEmail, String subject, String message);
}
