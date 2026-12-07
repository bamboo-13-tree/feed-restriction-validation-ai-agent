package kim.boot.ayfinal.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;

// 모든 필드의 Getter 메서드를 자동 생성
@Getter
// 모든 필드를 파라미터로 받는 생성자를 자동 생성
@AllArgsConstructor
// 상품 정보를 API 응답으로 전달하기 위한 DTO
public class ProductResponse {

    // 상품을 식별하는 고유 ID
    private Long productId;

    // 상품이 소속된 사업자의 ID
    private Long businessId;

    // 상품명
    private String productName;

    // 상품을 구분하기 위한 상품 코드
    private String productCode;

    // 상품의 현재 상태
    private String status;

    // 상품의 공급 제한 사유
    private String restrictionReason;

    // 상품 상태가 마지막으로 변경된 일시
    private LocalDateTime statusChangedAt;

    // 상품이 등록된 일시
    private LocalDateTime createdAt;

    // 상품 정보가 마지막으로 수정된 일시
    private LocalDateTime updatedAt;
}