package com.lms.manegment.system.service;

public interface EmailService {
    void sendPasswordResetEmail(String to, String resetToken);
    void sendEmailChangeConfirmation(String to, String newEmail, String token);
    void sendWelcomeEmail(String to, String firstName);
    void sendEnrollmentConfirmation(String to, String firstName, String courseName);
}
