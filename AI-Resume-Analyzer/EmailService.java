package com.example.AI.Resume.Analyzer;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    public void sendWelcomeEmail(String toEmail) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom("YOUR_GMAIL@gmail.com");
        message.setTo(toEmail);
        message.setSubject("Welcome to CareerScope! 🚀");
        message.setText("Hello!\n\nWelcome to CareerScope. We are thrilled to have you on board. Upload your resume today and let AI uncover your skill gaps to build a personalized preparation roadmap.\n\nBest,\nThe CareerScope Team");
        
        mailSender.send(message);
    }
}