package com.lms.manegment.system.service.impl;

import com.lms.manegment.system.service.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromEmail;

    @Value("${app.frontend.url}")
    private String frontendUrl;

    @Async
    @Override
    public void sendPasswordResetEmail(String to, String resetToken) {
        String resetLink = frontendUrl + "/reset-password?token=" + resetToken;
        String subject = "Password Reset Request - LMS";
        String body = "Hello,\n\nYou requested a password reset.\n\n" +
                "Click the link below to reset your password (valid for 30 minutes):\n" +
                resetLink + "\n\n" +
                "If you didn't request this, please ignore this email.\n\n" +
                "LMS Team";
        sendEmail(to, subject, body);
    }

    @Async
    @Override
    public void sendEmailChangeConfirmation(String to, String newEmail, String token) {
        String confirmLink = frontendUrl + "/confirm-email?token=" + token;
        String subject = "Confirm Email Change - LMS";
        String body = "Hello,\n\nYou requested to change your email to: " + newEmail + "\n\n" +
                "Click the link below to confirm (valid for 24 hours):\n" +
                confirmLink + "\n\n" +
                "If you didn't request this, please ignore this email.\n\n" +
                "LMS Team";
        sendEmail(to, subject, body);
    }

    @Async
    @Override
    public void sendWelcomeEmail(String to, String firstName) {
        String subject = "Welcome to LMS!";
        String body = "Hello " + firstName + ",\n\n" +
                "Welcome to the Learning Management System!\n\n" +
                "Your account has been created successfully.\n\n" +
                "Login at: " + frontendUrl + "\n\n" +
                "LMS Team";
        sendEmail(to, subject, body);
    }

    @Async
    @Override
    public void sendEnrollmentConfirmation(String to, String firstName, String courseName) {
        String subject = "Enrollment Confirmed - " + courseName;
        String body = "Hello " + firstName + ",\n\n" +
                "You have successfully enrolled in: " + courseName + "\n\n" +
                "Login to access your course: " + frontendUrl + "\n\n" +
                "LMS Team";
        sendEmail(to, subject, body);
    }

    private void sendEmail(String to, String subject, String body) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(to);
            message.setSubject(subject);
            message.setText(body);
            mailSender.send(message);
            log.info("Email sent to: {}", to);
        } catch (Exception e) {
            log.error("Failed to send email to {}: {}", to, e.getMessage());
        }
    }
}
