package com.starter.api.util;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import jakarta.mail.internet.MimeMessage;

@Service
@RequiredArgsConstructor
public class MailService {

    private final JavaMailSender mailSender;

    @Value("${mail.from:noreply@example.com}")
    private String from;

    @Value("${app.url:http://localhost:8080}")
    private String appUrl;

    @Async
    public void sendVerificationEmail(String toEmail, String name, String token) {
        String link = appUrl + "/api/v1/auth/verify-email?token=" + token;
        String subject = "Verify Your Email";
        String body = "<p>Hi " + name + ",</p>"
                + "<p>Please click the link below to verify your email address:</p>"
                + "<p><a href=\"" + link + "\">" + link + "</a></p>"
                + "<p>This link will expire in 24 hours.</p>";
        sendHtml(toEmail, subject, body);
    }

    @Async
    public void sendPasswordResetEmail(String toEmail, String name, String token) {
        String link = appUrl + "/reset-password?token=" + token;
        String subject = "Reset Your Password";
        String body = "<p>Hi " + name + ",</p>"
                + "<p>Click the link below to reset your password:</p>"
                + "<p><a href=\"" + link + "\">" + link + "</a></p>"
                + "<p>This link will expire in 1 hour.</p>"
                + "<p>If you did not request a password reset, please ignore this email.</p>";
        sendHtml(toEmail, subject, body);
    }

    private void sendHtml(String to, String subject, String htmlBody) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom(from);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(htmlBody, true);
            mailSender.send(message);
        } catch (Exception e) {
            // log but don't throw — email failure should not break the flow
            System.err.println("Failed to send email to " + to + ": " + e.getMessage());
        }
    }
}
