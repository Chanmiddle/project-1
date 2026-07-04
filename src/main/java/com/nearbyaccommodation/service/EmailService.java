package com.nearbyaccommodation.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class EmailService {

    private final JavaMailSender mailSender;
    private final String fromAddress;
    private final String adminAddress;

    public EmailService(
            JavaMailSender mailSender,
            @Value("${app.mail.from}") String fromAddress,
            @Value("${app.mail.admin-to}") String adminAddress
    ) {
        this.mailSender = mailSender;
        this.fromAddress = fromAddress;
        this.adminAddress = adminAddress;
    }

    public void sendPasswordReset(String to, String resetUrl) {
        send(to, "Reset your NAVCOM password", "Use this secure link to reset your password: " + resetUrl);
    }

    public void sendAdminNotification(String subject, String body) {
        if (!StringUtils.hasText(adminAddress)) {
            return;
        }
        send(adminAddress, subject, body);
    }

    public void send(String to, String subject, String body) {
        if (!StringUtils.hasText(to)) {
            throw new IllegalArgumentException("Email recipient is required.");
        }

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromAddress);
            message.setTo(to);
            message.setSubject(subject);
            message.setText(body);
            mailSender.send(message);
        } catch (MailException exception) {
            throw new IllegalStateException("Email delivery failed.", exception);
        }
    }
}
