package lk.jiat.v1.retrade_backend.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    public void sendWelcomeEmail(String toEmail,
                                 String name,
                                 String memberTag) {
        try {
            MimeMessage message =
                    mailSender.createMimeMessage();
            MimeMessageHelper helper =
                    new MimeMessageHelper(message, true);

            helper.setTo(toEmail);
            helper.setSubject(
                    "Welcome to ReTrade — " + memberTag);
            helper.setText(
                    "<div style='font-family:Arial,sans-serif;" +
                            "max-width:600px;margin:0 auto;" +
                            "padding:20px'>" +
                            "<h1 style='color:#8F4C38'>Welcome to ReTrade!</h1>" +
                            "<p>Hi <strong>" + name + "</strong>,</p>" +
                            "<p>You are now part of Sri Lanka's first " +
                            "certified hardware auction platform.</p>" +
                            "<div style='background:#FFF8F6;" +
                            "border:1px solid #8F4C38;" +
                            "border-radius:8px;padding:16px;" +
                            "margin:20px 0'>" +
                            "<p style='margin:0;color:#53433F'>" +
                            "Your unique member tag</p>" +
                            "<h2 style='margin:8px 0;color:#8F4C38'>" +
                            memberTag + "</h2>" +
                            "</div>" +
                            "<p>Start bidding on certified hardware today!</p>" +
                            "<p style='color:#85736E;font-size:12px'>" +
                            "— The ReTrade Team</p>" +
                            "</div>",
                    true);

            mailSender.send(message);

        } catch (MessagingException e) {
            e.printStackTrace();
        }
    }
}