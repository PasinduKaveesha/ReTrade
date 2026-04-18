package lk.jiat.v1.retrade_backend.controller;

import lk.jiat.v1.retrade_backend.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/notifications")
@CrossOrigin(origins = "*")
public class NotificationController {

    @Autowired
    private NotificationService notificationService;


    @PostMapping("/new-auction")
    public ResponseEntity<String> notifyNewAuction(
            @RequestParam String title,
            @RequestParam String category) {
        notificationService.sendToTopic(
                "new_auction",
                "New Auction Started! 🔨",
                title + " (" + category + ")" +
                        " — Bid now before it ends!",
                "new_auction_alert");
        return ResponseEntity.ok("Notification sent!");
    }


    @PostMapping("/auction-won")
    public ResponseEntity<String> notifyWinner(
            @RequestParam String deviceToken,
            @RequestParam String itemTitle,
            @RequestParam double winningBid) {
        notificationService.sendToDevice(
                deviceToken,
                "🏆 You Won the Auction!",
                "Congratulations! You won " +
                        itemTitle + " with a bid of LKR " +
                        String.format("%.0f", winningBid) +
                        ". Pick up within 7 days.",
                "auction_won");
        return ResponseEntity.ok(
                "Winner notification sent!");
    }


    @PostMapping("/send-topic")
    public ResponseEntity<String> sendToTopic(
            @RequestParam String topic,
            @RequestParam String title,
            @RequestParam String body,
            @RequestParam(required = false,
                    defaultValue = "general")
            String type) {
        notificationService.sendToTopic(
                topic, title, body, type);
        return ResponseEntity.ok("Sent to topic: " +
                topic);
    }
}