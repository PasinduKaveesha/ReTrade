package lk.jiat.v1.retrade_backend.repository;

import lk.jiat.v1.retrade_backend.model.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PaymentRepository
        extends JpaRepository<Payment, Long> {

    boolean existsByUserIdAndItemIdAndStatus(
            String userId, String itemId, String status);

    boolean existsByUserIdAndItemIdAndTypeAndStatusIn(
            String userId, String itemId,
            String type, List<String> statuses);

    List<Payment> findByUserIdAndItemId(
            String userId, String itemId);
}