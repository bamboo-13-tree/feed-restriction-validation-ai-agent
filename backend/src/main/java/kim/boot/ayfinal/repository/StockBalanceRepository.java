package kim.boot.ayfinal.repository;

import kim.boot.ayfinal.entity.StockBalance;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StockBalanceRepository
        extends JpaRepository<
                StockBalance,
                StockBalance.StockBalanceId> {

    List<StockBalance> findAllByBusinessIdOrderByExpiryDateAscLotIdAsc(
            Long businessId
    );

    StockBalance findByBusinessIdAndProductIdAndLotId(
            Long businessId,
            Long productId,
            Long lotId
    );
}
