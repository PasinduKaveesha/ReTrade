package lk.jiat.v1.retrade_backend.controller;

import lk.jiat.v1.retrade_backend.model.Payment;
import lk.jiat.v1.retrade_backend.repository.PaymentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/payments")
@CrossOrigin(origins = "*")
public class PaymentController {

    @Autowired
    private PaymentRepository paymentRepository;


    @PostMapping
    public ResponseEntity<Payment> savePayment(
            @RequestBody Payment payment) {
        payment.setTimestamp(LocalDateTime.now());
        Payment saved = paymentRepository.save(payment);
        return ResponseEntity.ok(saved);
    }

    @GetMapping("/check")
    public ResponseEntity<Boolean> checkFeePaid(
            @RequestParam String userId,
            @RequestParam String itemId) {
        boolean exists = paymentRepository
                .existsByUserIdAndItemIdAndTypeAndStatusIn(
                        userId, itemId, "commitment",
                        List.of("paid"));
        return ResponseEntity.ok(exists);
    }


    @GetMapping("/check-pickup")
    public ResponseEntity<Boolean> checkPickupPayment(
            @RequestParam String userId,
            @RequestParam String itemId) {
        boolean exists = paymentRepository
                .existsByUserIdAndItemIdAndTypeAndStatusIn(
                        userId, itemId,
                        "win",
                        java.util.List.of("paid", "cash_pending"));
        return ResponseEntity.ok(exists);
    }
}