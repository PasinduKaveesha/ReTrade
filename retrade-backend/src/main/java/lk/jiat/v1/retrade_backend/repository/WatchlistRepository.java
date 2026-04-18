package lk.jiat.v1.retrade_backend.repository;

import lk.jiat.v1.retrade_backend.model.Watchlist;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface WatchlistRepository extends JpaRepository<Watchlist, Long> {
    List<Watchlist> findByUserId(String userId);
    Optional<Watchlist> findByUserIdAndItemId(String userId, String itemId);
    void deleteByUserIdAndItemId(String userId, String itemId);
    boolean existsByUserIdAndItemId(String userId, String itemId);
}