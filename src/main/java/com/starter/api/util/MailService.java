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

    @Value("${app.frontend.url:http://localhost:3000}")
    private String frontendUrl;

    @Async
    public void sendVerificationEmail(String toEmail, String name, String token) {
        String link = frontendUrl + "/verify-email?token=" + token;
        String subject = "Verify Your Email";
        String body = baseTemplate(
                "<h2>Hi " + name + ",</h2>"
                + "<p>Please click the link below to verify your email address:</p>"
                + "<p><a href=\"" + link + "\" class=\"btn\">Verify Email</a></p>"
                + "<p>This link will expire in 24 hours.</p>"
        );
        sendHtml(toEmail, subject, body);
    }

    @Async
    public void sendPasswordResetEmail(String toEmail, String name, String token) {
        String link = frontendUrl + "/reset-password?token=" + token;
        String subject = "Reset Your Password";
        String body = baseTemplate(
                "<h2>Hi " + name + ",</h2>"
                + "<p>You requested a password reset. Click the link below to reset your password:</p>"
                + "<p><a href=\"" + link + "\" class=\"btn\">Reset Password</a></p>"
                + "<p>This link will expire in 1 hour.</p>"
        );
        sendHtml(toEmail, subject, body);
    }

    
    private String baseTemplate(String content) {
        return "<!DOCTYPE html>\n" +
               "<html lang=\"en\">\n" +
               "<head>\n" +
               "<meta charset=\"UTF-8\">\n" +
               "<style>\n" +
               "body { font-family: 'Helvetica Neue', Helvetica, Arial, sans-serif; background-color: #f3f4f6; margin: 0; padding: 0; }\n" +
               ".container { max-width: 600px; margin: 40px auto; background-color: #ffffff; border-radius: 8px; overflow: hidden; box-shadow: 0 4px 6px rgba(0, 0, 0, 0.05); }\n" +
               ".header { background-color: #1e293b; padding: 24px; text-align: center; }\n" +
               ".header h1 { color: #ffffff; margin: 0; font-size: 24px; font-weight: 600; letter-spacing: 1px; }\n" +
               ".content { padding: 32px; color: #334155; line-height: 1.6; font-size: 16px; }\n" +
               ".footer { background-color: #f8fafc; padding: 24px; text-align: center; font-size: 14px; color: #64748b; border-top: 1px solid #e2e8f0; }\n" +
               ".btn { display: inline-block; background-color: #2563eb; color: #ffffff !important; text-decoration: none; padding: 12px 24px; border-radius: 6px; font-weight: 600; margin: 24px 0; }\n" +
               "</style>\n" +
               "</head>\n" +
               "<body>\n" +
               "<div class=\"container\">\n" +
               "<div class=\"header\"><h1>Fid Starter API</h1></div>\n" +
               "<div class=\"content\">" + content + "</div>\n" +
               "<div class=\"footer\"><p>&copy; 2026 Fid Starter API. All rights reserved.</p><p>If you didn't request this email, you can safely ignore it.</p></div>\n" +
               "</div>\n" +
               "</body>\n" +
               "</html>";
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
