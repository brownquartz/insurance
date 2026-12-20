package com.learning2.insurance.service;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import com.learning2.insurance.enums.ClaimStatus;
import com.learning2.insurance.enums.InsuranceStatus;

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

    public void sendEmailWhenInsuranceStatusIsChanged(String to, InsuranceStatus status) {
        String subject = "Your insurance status is changed";
        String content = "It changed to " + status;
        sendEmail(to, subject, content);
    }

    public void sendEmailWhenInsuranceActiveIsChanged(String to, boolean active) {
        String subject = "Your insurance status is changed";
        String content;
        if (active) {
            content = "It is changed active. \nYou can use it";
        } else {
            content = "It is changed inactive. \nYou can't use it";
        }
        sendEmail(to, subject, content);
    }

    public void sendEmailWhenClaimStatusIsChanged(String to, ClaimStatus status) {
        String subject = "Your claim status is changed";
        String content = "It changed to " + status;
        sendEmail(to, subject, content);
    }

}