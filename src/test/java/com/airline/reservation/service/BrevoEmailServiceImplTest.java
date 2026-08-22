package com.airline.reservation.service;

import com.airline.reservation.exception.EmailSendException;
import com.airline.reservation.service.impl.BrevoEmailServiceImpl;
import jakarta.mail.Session;
import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.MailSendException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Properties;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BrevoEmailServiceImplTest {

    @Mock
    private JavaMailSender mailSender;

    @InjectMocks
    private BrevoEmailServiceImpl emailService;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(emailService, "senderEmail", "noreply@airline.com");
        ReflectionTestUtils.setField(emailService, "senderName", "Airline Reservation System");
    }

    @Test
    @DisplayName("Should successfully send email via JavaMailSender")
    void shouldSendEmailSuccessfully() {
        MimeMessage mimeMessage = new MimeMessage(Session.getInstance(new Properties()));
        when(mailSender.createMimeMessage()).thenReturn(mimeMessage);
        doNothing().when(mailSender).send(any(MimeMessage.class));

        assertDoesNotThrow(() ->
                emailService.sendEmail("passenger@airline.com", "Test Subject", "<p>Test Content</p>", true));

        verify(mailSender).createMimeMessage();
        verify(mailSender).send(mimeMessage);
    }

    @Test
    @DisplayName("Should throw EmailSendException when sender email is blank")
    void shouldThrowExceptionWhenSenderEmailMissing() {
        ReflectionTestUtils.setField(emailService, "senderEmail", "");

        EmailSendException ex = assertThrows(EmailSendException.class, () ->
                emailService.sendEmail("passenger@airline.com", "Test Subject", "<p>Content</p>", true));

        assertTrue(ex.getMessage().contains("not configured with a valid sender"));
        verifyNoInteractions(mailSender);
    }

    @Test
    @DisplayName("Should throw EmailSendException when JavaMailSender fails")
    void shouldThrowExceptionOnMailSenderFailure() {
        MimeMessage mimeMessage = new MimeMessage(Session.getInstance(new Properties()));
        when(mailSender.createMimeMessage()).thenReturn(mimeMessage);
        doThrow(new MailSendException("SMTP connection refused")).when(mailSender).send(any(MimeMessage.class));

        EmailSendException ex = assertThrows(EmailSendException.class, () ->
                emailService.sendEmail("passenger@airline.com", "Test Subject", "<p>Content</p>", true));

        assertTrue(ex.getMessage().contains("Failed to send email via Brevo SMTP"));
        verify(mailSender).send(mimeMessage);
    }

    @Test
    @DisplayName("Should compose and send welcome email")
    void shouldSendWelcomeEmail() {
        MimeMessage mimeMessage = new MimeMessage(Session.getInstance(new Properties()));
        when(mailSender.createMimeMessage()).thenReturn(mimeMessage);
        doNothing().when(mailSender).send(any(MimeMessage.class));

        assertDoesNotThrow(() ->
                emailService.sendWelcomeEmail("passenger@airline.com", "Alice Smith"));

        verify(mailSender).createMimeMessage();
        verify(mailSender).send(mimeMessage);
    }
}
