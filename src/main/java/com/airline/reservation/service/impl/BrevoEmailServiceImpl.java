package com.airline.reservation.service.impl;

import com.airline.reservation.exception.EmailSendException;
import com.airline.reservation.service.EmailService;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.io.UnsupportedEncodingException;

/**
 * Implementation of EmailService using Spring's JavaMailSender via Brevo SMTP relay.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class BrevoEmailServiceImpl implements EmailService {

    private final JavaMailSender mailSender;

    @Value("${brevo.sender-email:}")
    private String senderEmail;

    @Value("${brevo.sender-name:Airline Reservation System}")
    private String senderName;

    @Override
    public void sendEmail(String toEmail, String subject, String content, boolean isHtml) {
        if (senderEmail == null || senderEmail.isBlank()) {
            log.error("Brevo sender email is not configured; email dispatch aborted.");
            throw new EmailSendException("Email service is not configured with a valid sender address.");
        }

        try {
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, "UTF-8");

            helper.setFrom(senderEmail, senderName);
            helper.setTo(toEmail);
            helper.setSubject(subject);
            helper.setText(content, isHtml);

            mailSender.send(mimeMessage);
            log.info("Email successfully dispatched to {}", toEmail);

        } catch (MessagingException | UnsupportedEncodingException e) {
            log.error("Failed to compose email for {}: {}", toEmail, e.getMessage());
            throw new EmailSendException("Failed to compose email: " + e.getMessage(), e);
        } catch (Exception e) {
            log.error("Failed to send email via Brevo SMTP to {}: {}", toEmail, e.getMessage());
            throw new EmailSendException("Failed to send email via Brevo SMTP: " + e.getMessage(), e);
        }
    }

    @Override
    public void sendWelcomeEmail(String toEmail, String recipientName) {
        String subject = "Welcome to Airline Reservation System";
        String htmlBody = String.format("""
                <!DOCTYPE html>
                <html>
                <head>
                    <meta charset="UTF-8">
                    <style>
                        body { font-family: 'Segoe UI', Arial, sans-serif; background-color: #f4f6f9; margin: 0; padding: 20px; }
                        .container { max-width: 600px; margin: 0 auto; background: #ffffff; border-radius: 8px; overflow: hidden; box-shadow: 0 4px 6px rgba(0,0,0,0.1); }
                        .header { background: #0052cc; color: #ffffff; padding: 24px; text-align: center; }
                        .content { padding: 32px 24px; color: #333333; line-height: 1.6; }
                        .footer { background: #f8fafc; padding: 16px; text-align: center; font-size: 12px; color: #64748b; }
                    </style>
                </head>
                <body>
                    <div class="container">
                        <div class="header">
                            <h1 style="margin: 0; font-size: 24px;">Welcome Aboard!</h1>
                        </div>
                        <div class="content">
                            <p>Hello <strong>%s</strong>,</p>
                            <p>Thank you for creating an account with the <strong>Airline Reservation System</strong>. Your account has been successfully verified.</p>
                            <p>You can now search for flights, book reservations, select seats, and manage your travel itineraries.</p>
                            <p>Safe travels,<br><strong>Airline Reservation Team</strong></p>
                        </div>
                        <div class="footer">
                            &copy; 2026 Airline Reservation System. All rights reserved.
                        </div>
                    </div>
                </body>
                </html>
                """, recipientName != null && !recipientName.isBlank() ? recipientName : "Passenger");

        sendEmail(toEmail, subject, htmlBody, true);
    }

    @Override
    public void sendNotificationEmail(String toEmail, String subject, String message) {
        String htmlBody = String.format("""
                <!DOCTYPE html>
                <html>
                <body style="font-family: Arial, sans-serif; padding: 20px;">
                    <h2>%s</h2>
                    <p>%s</p>
                    <hr>
                    <small>Airline Reservation System Notification</small>
                </body>
                </html>
                """, subject, message);

        sendEmail(toEmail, subject, htmlBody, true);
    }
}
