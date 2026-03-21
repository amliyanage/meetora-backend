package com.meetora.backend.service;

import lombok.RequiredArgsConstructor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmailService {
    private final JavaMailSender mailSender;

    public void sendOtpEmail(String toEmail, String otpCode) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(toEmail);
        message.setSubject("Video Meet - Email Verification OTP");
        message.setText(
                "Hello!\n\n" +
                        "Your OTP code is: " + otpCode + "\n\n" +
                        "This code expires in 5 minutes \n" +
                        "If you did not register, ignore this email"
        );
        mailSender.send(message);
    }
}
