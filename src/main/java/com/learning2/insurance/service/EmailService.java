package com.learning2.insurance.service;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {
    private JavaMailSender mailSender;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendEmail(String to, String subject, String text) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(to);
        message.setSubject(subject);
        message.setText(text);
        mailSender.send(message);
    }

    public String sendVerifyEmail(String to) {
        SimpleMailMessage message = new SimpleMailMessage();
        String mailContent = "ABCDEF";
        message.setTo(to);
        message.setSubject("認証コード");
        message.setText(mailContent);
        mailSender.send(message);
        return mailContent;
    }
}