package lk.jiat.v1.retrade_backend.controller;

import lk.jiat.v1.retrade_backend.model.Auction;
import lk.jiat.v1.retrade_backend.model.Bid;
import lk.jiat.v1.retrade_backend.repository.AuctionRepository;
import lk.jiat.v1.retrade_backend.repository.BidRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/bids")
@CrossOrigin(origins = "*")
public class BidController {

    @Autowired
    private BidRepository bidRepository;

    @Autowired
    private AuctionRepository auctionRepository;


    @PostMapping
    public ResponseEntity<Bid> placeBid(
            @RequestBody Bid bid) {
        bid.setTimestamp(LocalDateTime.now());
        Bid saved = bidRepository.save(bid);


        Optional<Auction> optAuction =
                auctionRepository.findByItemId(
                        bid.getItemId());
        if (optAuction.isPresent()) {
            Auction auction = optAuction.get();
            if (bid.getAmount() > auction.getCurrentBid()) {
                auction.setCurrentBid(bid.getAmount());
            }
            auction.setBidsCount(
                    auction.getBidsCount() + 1);
            auctionRepository.save(auction);
        }

        return ResponseEntity.ok(saved);
    }


    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Bid>> getBidsByUser(
            @PathVariable String userId) {
        return ResponseEntity.ok(
                bidRepository.findByUserId(userId));
    }
}