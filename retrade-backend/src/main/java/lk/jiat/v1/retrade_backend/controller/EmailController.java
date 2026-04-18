package lk.jiat.v1.retrade_backend.controller;

import lk.jiat.v1.retrade_backend.service.EmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/email")
@CrossOrigin(origins = "*")
public class EmailController {

    @Autowired
    private EmailService emailService;

    @PostMapping("/welcome")
    public ResponseEntity<String> sendWelcomeEmail(
            @RequestParam String email,
            @RequestParam String name,
            @RequestParam String memberTag) {
        emailService.sendWelcomeEmail(
                email, name, memberTag);
        return ResponseEntity.ok("Email sent!");
    }
}