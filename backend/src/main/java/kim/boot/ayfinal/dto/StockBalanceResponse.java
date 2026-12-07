package kim.boot.ayfinal.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDate;

// 모든 필드의 Getter 메서드를 자동 생성
@Getter
// 모든 필드를 파라미터로 받는 생성자를 자동 생성
@AllArgsConstructor
// 현재 재고 잔량 정보를 API 응답으로 전달하기 위한 DTO
public class StockBalanceResponse {

    // 재고가 소속된 사업자의 ID
    private Long businessId;

    // 재고에 해당하는 상품의 ID
    private Long productId;

    // 재고에 해당하는 Lot의 ID
    private Long lotId;

    // 현재 출고 가능한 재고 수량
    private BigDecimal availableQuantity;

    // Lot의 유통기한
    private LocalDate expiryDate;

    // 상품의 현재 상태
    private String productStatus;

    // Lot의 현재 상태
    private String lotStatus;
}