package lk.jiat.v1.retrade_backend.controller;

import lk.jiat.v1.retrade_backend.model.Auction;
import lk.jiat.v1.retrade_backend.model.Bid;
import lk.jiat.v1.retrade_backend.model.Payment;
import lk.jiat.v1.retrade_backend.repository.AuctionRepository;
import lk.jiat.v1.retrade_backend.repository.BidRepository;
import lk.jiat.v1.retrade_backend.repository.PaymentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = "*")
public class AdminController {

    @Autowired
    private AuctionRepository auctionRepository;

    @Autowired
    private BidRepository bidRepository;

    @Autowired
    private PaymentRepository paymentRepository;


    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>>
    getStats() {
        Map<String, Object> stats = new HashMap<>();
        LocalDateTime now = LocalDateTime.now();

        List<Auction> allAuctions =
                auctionRepository.findAll();
        long activeCount = allAuctions.stream()
                .filter(a -> a.getEndTime() != null &&
                        a.getEndTime().isAfter(now))
                .count();
        long endedCount = allAuctions.stream()
                .filter(a -> a.getEndTime() != null &&
                        a.getEndTime().isBefore(now))
                .count();

        List<Bid> allBids = bidRepository.findAll();
        List<Payment> allPayments =
                paymentRepository.findAll();

        double totalRevenue = allPayments.stream()
                .filter(p -> "paid".equals(p.getStatus()))
                .mapToDouble(p -> p.getAmount() != null ?
                        p.getAmount() : 0)
                .sum();

        stats.put("totalAuctions", allAuctions.size());
        stats.put("activeAuctions", activeCount);
        stats.put("endedAuctions", endedCount);
        stats.put("totalBids", allBids.size());
        stats.put("totalRevenue", totalRevenue);
        stats.put("totalPayments", allPayments.size());

        return ResponseEntity.ok(stats);
    }


    @GetMapping("/auctions")
    public ResponseEntity<List<Auction>>
    getAllAuctions() {
        return ResponseEntity.ok(
                auctionRepository.findAll());
    }


    @DeleteMapping("/auctions/{itemId}")
    public ResponseEntity<?> deleteAuction(
            @PathVariable String itemId) {
        Optional<Auction> auction =
                auctionRepository.findByItemId(itemId);
        if (auction.isPresent()) {
            auctionRepository.delete(auction.get());
            return ResponseEntity.ok("Deleted");
        }
        return ResponseEntity.notFound().build();
    }


    @PutMapping("/auctions/{itemId}")
    public ResponseEntity<Auction> updateAuction(
            @PathVariable String itemId,
            @RequestBody Auction updated) {
        Optional<Auction> optAuction =
                auctionRepository.findByItemId(itemId);
        if (optAuction.isPresent()) {
            Auction auction = optAuction.get();
            auction.setTitle(updated.getTitle());
            auction.setCategory(updated.getCategory());
            auction.setCurrentBid(updated.getCurrentBid());
            auction.setEndTime(updated.getEndTime());
            auction.setImageUrl(updated.getImageUrl());
            auction.setConditionStatus(
                    updated.getConditionStatus());
            auction.setSerialNumber(
                    updated.getSerialNumber());
            auction.setOperatingTemp(
                    updated.getOperatingTemp());
            auction.setClockSpeed(updated.getClockSpeed());
            auction.setBenchmarkScore(
                    updated.getBenchmarkScore());
            auction.setVideoUrl(updated.getVideoUrl());
            auction.setStatus(updated.getStatus());
            auctionRepository.save(auction);
            return ResponseEntity.ok(auction);
        }
        return ResponseEntity.notFound().build();
    }


    @GetMapping("/auctions/{itemId}/bids")
    public ResponseEntity<List<Bid>> getBidsForAuction(
            @PathVariable String itemId) {
        return ResponseEntity.ok(
                bidRepository.findByItemId(itemId));
    }


    @GetMapping("/payments")
    public ResponseEntity<List<Payment>>
    getAllPayments() {
        return ResponseEntity.ok(
                paymentRepository.findAll());
    }


    @PutMapping("/payments/{id}/mark-paid")
    public ResponseEntity<Payment> markPaymentPaid(
            @PathVariable Long id) {
        Optional<Payment> optPayment =
                paymentRepository.findById(id);
        if (optPayment.isPresent()) {
            Payment payment = optPayment.get();
            payment.setStatus("paid");
            paymentRepository.save(payment);
            return ResponseEntity.ok(payment);
        }
        return ResponseEntity.notFound().build();
    }
}