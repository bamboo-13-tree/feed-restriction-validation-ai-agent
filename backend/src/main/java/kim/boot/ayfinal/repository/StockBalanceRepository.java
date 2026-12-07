package kim.boot.ayfinal.repository;

import kim.boot.ayfinal.entity.StockBalance;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

// StockBalance Entity의 데이터 접근을 담당하고 복합키 기반의 기본 CRUD 기능을 제공하는 Repository
public interface StockBalanceRepository
        extends JpaRepository<
                StockBalance,
                StockBalance.StockBalanceId> {

    // businessId와 일치하는 전체 재고를 유통기한과 lotId 기준 오름차순으로 조회하는 Query Method
    List<StockBalance> findAllByBusinessIdOrderByExpiryDateAscLotIdAsc(
            Long businessId
    );

    // businessId, productId, lotId가 모두 일치하는 하나의 재고를 조회하는 Query Method
    StockBalance findByBusinessIdAndProductIdAndLotId(
            Long businessId,
            Long productId,
            Long lotId
    );
}
