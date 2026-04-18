package lk.jiat.v1.retrade_backend.repository;


import lk.jiat.v1.retrade_backend.model.Bid;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface BidRepository extends JpaRepository<Bid, Long> {
    List<Bid> findByUserId(String userId);
    List<Bid> findByItemId(String itemId);
    Bid findTopByItemIdOrderByAmountDesc(String itemId);
    
}