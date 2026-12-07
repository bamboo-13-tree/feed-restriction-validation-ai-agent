package kim.boot.ayfinal.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;

// 모든 필드의 Getter 메서드를 자동 생성
@Getter
// 모든 필드를 파라미터로 받는 생성자를 자동 생성
@AllArgsConstructor
// 출고 정보를 API 응답으로 전달하기 위한 DTO
public class ShipmentResponse {

    // 출고를 식별하는 고유 ID
    private Long shipmentId;

    // 출고가 소속된 사업자의 ID
    private Long businessId;

    // 출고와 연결된 주문의 ID
    private Long orderId;

    // 출고의 현재 상태
    private String status;

    // 출고가 확정된 일시
    private LocalDateTime confirmedAt;

    // 출고가 등록된 일시
    private LocalDateTime createdAt;
}