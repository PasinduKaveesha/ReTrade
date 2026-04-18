package lk.jiat.v1.retrade_backend.controller;

import lk.jiat.v1.retrade_backend.model.Auction;
import lk.jiat.v1.retrade_backend.repository.AuctionRepository;
import lk.jiat.v1.retrade_backend.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/auctions")
@CrossOrigin(origins = "*")
public class AuctionController {

    @Autowired
    private AuctionRepository auctionRepository;


    @GetMapping
    public ResponseEntity<List<Auction>> getAllAuctions() {
        List<Auction> all =
                auctionRepository.findByStatus("active");
        LocalDateTime now = LocalDateTime.now();
        List<Auction> live = new ArrayList<>();
        for (Auction auction : all) {
            if (auction.getEndTime() != null &&
                    auction.getEndTime().isAfter(now)) {
                live.add(auction);
            }
        }
        return ResponseEntity.ok(live);
    }


    @GetMapping("/{itemId}")
    public ResponseEntity<Auction> getAuctionById(
            @PathVariable String itemId) {
        Optional<Auction> auction =
                auctionRepository.findByItemId(itemId);
        return auction.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }


    @GetMapping("/category/{category}")
    public ResponseEntity<List<Auction>>
    getAuctionsByCategory(
            @PathVariable String category) {
        List<Auction> all =
                auctionRepository.findByCategoryAndStatus(
                        category, "active");
        LocalDateTime now = LocalDateTime.now();
        List<Auction> live = new ArrayList<>();
        for (Auction a : all) {
            if (a.getEndTime() != null &&
                    a.getEndTime().isAfter(now)) {
                live.add(a);
            }
        }
        return ResponseEntity.ok(live);
    }


    @Autowired
    private NotificationService notificationService;

    @PostMapping
    public ResponseEntity<Auction> createAuction(
            @RequestBody Auction auction) {
        if (auction.getItemId() == null ||
                auction.getItemId().isEmpty()) {
            auction.setItemId(UUID.randomUUID()
                    .toString().substring(0, 8));
        }
        if (auction.getBidsCount() == null) {
            auction.setBidsCount(0);
        }
        Auction saved = auctionRepository.save(auction);


        notificationService.sendToTopic(
                "new_auction",
                "New Auction Started! 🔨",
                saved.getTitle() +
                        " (" + saved.getCategory() + ")" +
                        " — Bid now before it ends!",
                "new_auction_alert");

        return ResponseEntity.ok(saved);
    }


    @PutMapping("/{itemId}/bid")
    public ResponseEntity<Auction> updateBid(
            @PathVariable String itemId,
            @RequestParam Double amount) {
        Optional<Auction> optAuction =
                auctionRepository.findByItemId(itemId);
        if (optAuction.isPresent()) {
            Auction auction = optAuction.get();
            auction.setCurrentBid(amount);
            auction.setBidsCount(
                    auction.getBidsCount() + 1);
            auctionRepository.save(auction);
            return ResponseEntity.ok(auction);
        }
        return ResponseEntity.notFound().build();
    }


}