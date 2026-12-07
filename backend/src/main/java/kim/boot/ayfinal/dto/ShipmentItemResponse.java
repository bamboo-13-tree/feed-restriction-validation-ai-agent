package kim.boot.ayfinal.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;

// 모든 필드의 Getter 메서드를 자동 생성
@Getter
// 모든 필드를 파라미터로 받는 생성자를 자동 생성
@AllArgsConstructor
// 출고 품목 정보를 API 응답으로 전달하기 위한 DTO
public class ShipmentItemResponse {

    // 출고 품목을 식별하는 고유 ID
    private Long shipmentItemId;

    // 출고를 식별하는 ID
    private Long shipmentId;

    // 출고 품목과 연결된 주문 품목의 ID
    private Long orderItemId;

    // 출고할 상품의 ID
    private Long productId;

    // 출고할 Lot의 ID
    private Long lotId;

    // 해당 Lot에서 출고할 수량
    private BigDecimal quantity;
}