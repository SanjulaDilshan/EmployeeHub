package com.employeehub.backend.service;

import com.employeehub.backend.exception.BusinessException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username:}")
    private String senderEmail;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendEmail(
            String recipient,
            String subject,
            String message) {

        if (senderEmail == null || senderEmail.isBlank()) {
            throw new BusinessException(
                    "Email service is not configured. Please contact an administrator."
            );
        }

        SimpleMailMessage email = new SimpleMailMessage();
        email.setFrom(senderEmail.trim());
        email.setTo(recipient);
        email.setSubject(subject);
        email.setText(message);

        try {
            mailSender.send(email);
        } catch (MailException ex) {
            throw new BusinessException(
                    "Failed to send email. Please check mail configuration or try again later."
            );
        }
    }

    public void sendPasswordResetOtp(
            String recipient,
            String fullName,
            String otp,
            int expiryMinutes) {

        String greetingName = (fullName != null && !fullName.isBlank())
                ? fullName.trim()
                : "User";

        String subject = "EmployeeHub Password Reset OTP";
        String body = """
                Hello %s,

                We received a request to reset your EmployeeHub account password.

                Your One-Time Password (OTP) is: %s

                This OTP will expire in %d minutes. Do not share this code with anyone.

                If you did not request a password reset, you can safely ignore this email.

                Regards,
                EmployeeHub Support
                """.formatted(greetingName, otp, expiryMinutes);

        sendEmail(recipient, subject, body);
    }
}
