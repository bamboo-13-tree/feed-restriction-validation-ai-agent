package kim.boot.ayfinal.repository;

import kim.boot.ayfinal.entity.StockMovement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StockMovementRepository extends JpaRepository<StockMovement, Long> {

    // businessId와 일치하는 전체 재고 이동을 발생 일시와 movementId 기준 내림차순으로 조회하는 Query Method
    List<StockMovement> findAllByBusinessIdOrderByOccurredAtDescMovementIdDesc(
            Long businessId
    );

    // idempotencyKey와 일치하는 재고 이동 데이터의 존재 여부를 확인하는 Query Method
    boolean existsByIdempotencyKey(String idempotencyKey);
}
