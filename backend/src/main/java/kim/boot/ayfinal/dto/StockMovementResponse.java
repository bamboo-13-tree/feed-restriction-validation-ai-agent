package kim.boot.ayfinal.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

// 모든 필드의 Getter 메서드를 자동 생성
@Getter
// 모든 필드를 파라미터로 받는 생성자를 자동 생성
@AllArgsConstructor
// 재고 증감 내역 정보를 API 응답으로 전달하기 위한 DTO
public class StockMovementResponse {

    // 재고 이동 내역을 식별하는 고유 ID
    private Long movementId;

    // 재고 이동이 발생한 사업자의 ID
    private Long businessId;

    // 재고 이동이 발생한 상품의 ID
    private Long productId;

    // 재고 이동이 발생한 Lot의 ID
    private Long lotId;

    // 재고 이동과 연결된 출고 품목의 ID
    private Long shipmentItemId;

    // 입고 또는 출고 등의 재고 이동 유형
    private String movementType;

    // 재고 이동으로 증가하거나 감소한 수량
    private BigDecimal quantityDelta;

    // 동일한 재고 이동의 중복 처리를 방지하기 위한 멱등성 키
    private String idempotencyKey;

    // 재고 이동이 발생한 일시
    private LocalDateTime occurredAt;
}