package kim.boot.ayfinal.service;

import kim.boot.ayfinal.dto.LotResponse;
import kim.boot.ayfinal.dto.RestrictionRequest;
import kim.boot.ayfinal.entity.Lot;
import kim.boot.ayfinal.entity.Product;
import kim.boot.ayfinal.repository.BusinessRepository;
import kim.boot.ayfinal.repository.LotRepository;
import kim.boot.ayfinal.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class LotService {

    private final BusinessRepository businessRepository;
    private final ProductRepository productRepository;
    private final LotRepository lotRepository;

    @Transactional(readOnly = true)
    public List<LotResponse> getLots(Long businessId) {
        validateBusinessId(businessId);
        validateBusinessExists(businessId);

        List<Lot> lots =
                lotRepository.findAllByBusinessIdOrderByLotIdAsc(businessId);
        List<LotResponse> responses = new ArrayList<>();

        for (Lot lot : lots) {
            responses.add(toLotResponse(lot));
        }

        return responses;
    }

    @Transactional
    public LotResponse restrictLot(
            Long businessId,
            Long lotId,
            RestrictionRequest request
    ) {
        Lot lot = getLotForChange(businessId, lotId);
        validateConnectedProduct(lot);
        String restrictionReason = validateRestrictionReason(request);

        if (!"AVAILABLE".equals(lot.getStatus())) {
            throw new RuntimeException(
                    "CONFLICT|AVAILABLE 상태인 Lot만 공급 제한할 수 있습니다."
            );
        }

        LocalDateTime changedAt = LocalDateTime.now();
        lot.restrictSupply(restrictionReason, changedAt);

        return toLotResponse(lot);
    }

    @Transactional
    public LotResponse updateLotRestrictionReason(
            Long businessId,
            Long lotId,
            RestrictionRequest request
    ) {
        Lot lot = getLotForChange(businessId, lotId);
        validateConnectedProduct(lot);
        String restrictionReason = validateRestrictionReason(request);

        validateLotRestricted(lot);

        LocalDateTime changedAt = LocalDateTime.now();
        lot.changeRestrictionReason(restrictionReason, changedAt);

        return toLotResponse(lot);
    }

    @Transactional
    public LotResponse releaseLotRestriction(Long businessId, Long lotId) {
        Lot lot = getLotForChange(businessId, lotId);
        validateConnectedProduct(lot);

        validateLotRestricted(lot);

        if (lot.getExpiryDate().isBefore(LocalDate.now())) {
            throw new RuntimeException(
                    "CONFLICT|유통기한이 지난 Lot은 공급 제한을 해제할 수 없습니다."
            );
        }

        LocalDateTime changedAt = LocalDateTime.now();
        lot.releaseSupplyRestriction(changedAt);

        return toLotResponse(lot);
    }

    private Lot getLotForChange(Long businessId, Long lotId) {
        validateBusinessId(businessId);
        validateLotId(lotId);
        validateBusinessExists(businessId);

        Lot lot = lotRepository.findByLotId(lotId);

        if (lot == null) {
            throw new RuntimeException("NOT_FOUND|Lot을 찾을 수 없습니다.");
        }

        if (!businessId.equals(lot.getBusinessId())) {
            throw new RuntimeException(
                    "CONFLICT|Lot이 선택한 사업자에 속하지 않습니다."
            );
        }

        return lot;
    }

    private void validateConnectedProduct(Lot lot) {
        Product product = productRepository.findByProductId(lot.getProductId());

        if (product == null) {
            throw new RuntimeException(
                    "CONFLICT|Lot에 연결된 상품을 찾을 수 없습니다."
            );
        }

        if (!lot.getBusinessId().equals(product.getBusinessId())) {
            throw new RuntimeException(
                    "CONFLICT|Lot과 연결된 상품의 사업자가 일치하지 않습니다."
            );
        }
    }

    private void validateBusinessId(Long businessId) {
        if (businessId == null || businessId <= 0) {
            throw new RuntimeException(
                    "BAD_REQUEST|사업자 ID가 올바르지 않습니다."
            );
        }
    }

    private void validateLotId(Long lotId) {
        if (lotId == null || lotId <= 0) {
            throw new RuntimeException(
                    "BAD_REQUEST|Lot ID가 올바르지 않습니다."
            );
        }
    }

    private void validateBusinessExists(Long businessId) {
        if (!businessRepository.existsById(businessId)) {
            throw new RuntimeException("NOT_FOUND|사업자를 찾을 수 없습니다.");
        }
    }

    private String validateRestrictionReason(RestrictionRequest request) {
        if (request == null || request.getRestrictionReason() == null
                || request.getRestrictionReason().isNull()) {
            throw new RuntimeException("BAD_REQUEST|제한 사유를 입력해 주세요.");
        }

        if (!request.getRestrictionReason().isTextual()) {
            throw new RuntimeException(
                    "BAD_REQUEST|제한 사유의 데이터 타입이 올바르지 않습니다."
            );
        }

        String restrictionReason = request.getRestrictionReason().textValue();

        if (restrictionReason.isBlank()) {
            throw new RuntimeException("BAD_REQUEST|제한 사유를 입력해 주세요.");
        }

        if (restrictionReason.getBytes(StandardCharsets.UTF_8).length > 255) {
            throw new RuntimeException(
                    "BAD_REQUEST|제한 사유는 255바이트를 초과할 수 없습니다."
            );
        }

        return restrictionReason;
    }

    private void validateLotRestricted(Lot lot) {
        if (!"SUPPLY_RESTRICTED".equals(lot.getStatus())) {
            throw new RuntimeException(
                    "CONFLICT|SUPPLY_RESTRICTED 상태인 Lot만 변경할 수 있습니다."
            );
        }
    }

    private LotResponse toLotResponse(Lot lot) {
        return new LotResponse(
                lot.getLotId(),
                lot.getBusinessId(),
                lot.getProductId(),
                lot.getLotNumber(),
                lot.getManufacturedDate(),
                lot.getExpiryDate(),
                lot.getStatus(),
                lot.getRestrictionReason(),
                lot.getStatusChangedAt(),
                lot.getCreatedAt(),
                lot.getUpdatedAt()
        );
    }
}
