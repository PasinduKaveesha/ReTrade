package lk.jiat.v1.retrade_backend.repository;


import lk.jiat.v1.retrade_backend.model.Auction;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface AuctionRepository extends JpaRepository<Auction, Long> {
    List<Auction> findByStatus(String status);
    List<Auction> findByCategory(String category);
    Optional<Auction> findByItemId(String itemId);
    List<Auction> findByCategoryAndStatus(String category, String status);
}