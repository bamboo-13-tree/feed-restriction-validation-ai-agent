package kim.boot.ayfinal.repository;

import kim.boot.ayfinal.entity.StockMovement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StockMovementRepository extends JpaRepository<StockMovement, Long> {

    List<StockMovement> findAllByBusinessIdOrderByOccurredAtDescMovementIdDesc(
            Long businessId
    );

    boolean existsByIdempotencyKey(String idempotencyKey);
}
