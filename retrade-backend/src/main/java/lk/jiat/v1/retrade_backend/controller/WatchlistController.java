package lk.jiat.v1.retrade_backend.controller;

import lk.jiat.v1.retrade_backend.model.Auction;
import lk.jiat.v1.retrade_backend.model.Watchlist;
import lk.jiat.v1.retrade_backend.repository.AuctionRepository;
import lk.jiat.v1.retrade_backend.repository.WatchlistRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/watchlist")
@CrossOrigin(origins = "*")
public class WatchlistController {

    @Autowired
    private WatchlistRepository watchlistRepository;

    @Autowired
    private AuctionRepository auctionRepository;


    @GetMapping("/{userId}")
    public ResponseEntity<List<Auction>> getWatchlist(
            @PathVariable String userId) {
        List<Watchlist> entries =
                watchlistRepository.findByUserId(userId);
        List<Auction> auctions = new ArrayList<>();
        for (Watchlist entry : entries) {
            auctionRepository
                    .findByItemId(entry.getItemId())
                    .ifPresent(auctions::add);
        }
        return ResponseEntity.ok(auctions);
    }


    @PostMapping
    public ResponseEntity<?> addToWatchlist(
            @RequestBody Watchlist watchlist) {
        if (watchlistRepository.existsByUserIdAndItemId(
                watchlist.getUserId(),
                watchlist.getItemId())) {
            return ResponseEntity.badRequest()
                    .body("Already in watchlist");
        }
        watchlist.setAddedAt(LocalDateTime.now());
        Watchlist saved =
                watchlistRepository.save(watchlist);
        return ResponseEntity.ok(saved);
    }


    @DeleteMapping("/{userId}/{itemId}")
    @Transactional
    public ResponseEntity<?> removeFromWatchlist(
            @PathVariable String userId,
            @PathVariable String itemId) {
        watchlistRepository
                .deleteByUserIdAndItemId(userId, itemId);
        return ResponseEntity.ok("Removed");
    }


    @GetMapping("/check/{userId}/{itemId}")
    public ResponseEntity<Boolean> checkWatchlist(
            @PathVariable String userId,
            @PathVariable String itemId) {
        boolean exists = watchlistRepository
                .existsByUserIdAndItemId(userId, itemId);
        return ResponseEntity.ok(exists);
    }
}