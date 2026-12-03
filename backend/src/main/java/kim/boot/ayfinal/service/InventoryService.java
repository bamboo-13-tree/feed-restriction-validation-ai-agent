package kim.boot.ayfinal.service;

import kim.boot.ayfinal.dto.StockBalanceResponse;
import kim.boot.ayfinal.dto.StockMovementResponse;
import kim.boot.ayfinal.entity.StockBalance;
import kim.boot.ayfinal.entity.StockMovement;
import kim.boot.ayfinal.repository.BusinessRepository;
import kim.boot.ayfinal.repository.StockBalanceRepository;
import kim.boot.ayfinal.repository.StockMovementRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class InventoryService {

    private final BusinessRepository businessRepository;
    private final StockBalanceRepository stockBalanceRepository;
    private final StockMovementRepository stockMovementRepository;

    @Transactional(readOnly = true)
    public List<StockBalanceResponse> getStockBalances(Long businessId) {
        validateBusiness(businessId);

        List<StockBalance> stockBalances =
                stockBalanceRepository
                        .findAllByBusinessIdOrderByExpiryDateAscLotIdAsc(
                                businessId
                        );
        List<StockBalanceResponse> responses = new ArrayList<>();

        for (StockBalance stockBalance : stockBalances) {
            responses.add(toStockBalanceResponse(stockBalance));
        }

        return responses;
    }

    @Transactional(readOnly = true)
    public List<StockMovementResponse> getStockMovements(Long businessId) {
        validateBusiness(businessId);

        List<StockMovement> stockMovements =
                stockMovementRepository
                        .findAllByBusinessIdOrderByOccurredAtDescMovementIdDesc(
                                businessId
                        );
        List<StockMovementResponse> responses = new ArrayList<>();

        for (StockMovement stockMovement : stockMovements) {
            responses.add(toStockMovementResponse(stockMovement));
        }

        return responses;
    }

    private void validateBusiness(Long businessId) {
        if (businessId == null || businessId <= 0) {
            throw new RuntimeException(
                    "BAD_REQUEST|사업자 ID가 올바르지 않습니다."
            );
        }

        if (!businessRepository.existsById(businessId)) {
            throw new RuntimeException("NOT_FOUND|사업자를 찾을 수 없습니다.");
        }
    }

    private StockBalanceResponse toStockBalanceResponse(
            StockBalance stockBalance
    ) {
        return new StockBalanceResponse(
                stockBalance.getBusinessId(),
                stockBalance.getProductId(),
                stockBalance.getLotId(),
                stockBalance.getAvailableQuantity(),
                stockBalance.getExpiryDate(),
                stockBalance.getProductStatus(),
                stockBalance.getLotStatus()
        );
    }

    private StockMovementResponse toStockMovementResponse(
            StockMovement stockMovement
    ) {
        return new StockMovementResponse(
                stockMovement.getMovementId(),
                stockMovement.getBusinessId(),
                stockMovement.getProductId(),
                stockMovement.getLotId(),
                stockMovement.getShipmentItemId(),
                stockMovement.getMovementType(),
                stockMovement.getQuantityDelta(),
                stockMovement.getIdempotencyKey(),
                stockMovement.getOccurredAt()
        );
    }
}
