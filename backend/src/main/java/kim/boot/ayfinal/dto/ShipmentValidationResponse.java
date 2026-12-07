package kim.boot.ayfinal.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

// 모든 필드의 Getter 메서드를 자동 생성
@Getter
// 모든 필드를 파라미터로 받는 생성자를 자동 생성
@AllArgsConstructor
// 출고 사전 검증 결과를 API 응답으로 전달하기 위한 DTO
public class ShipmentValidationResponse {

    // 출고 사전 검증의 성공 여부
    private boolean valid;

    // 검증한 출고의 ID
    private Long shipmentId;

    // 검증한 출고 품목의 개수
    private int itemCount;

    // 출고 사전 검증 결과에 대한 메시지
    private String message;
}