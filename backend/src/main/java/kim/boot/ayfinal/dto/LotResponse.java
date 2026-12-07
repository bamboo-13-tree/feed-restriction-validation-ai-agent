package kim.boot.ayfinal.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDate;
import java.time.LocalDateTime;

// 모든 필드의 Getter 메서드를 자동 생성
@Getter
// 모든 필드를 파라미터로 받는 생성자를 자동 생성
@AllArgsConstructor
// Lot 정보를 API 응답으로 전달하기 위한 DTO
public class LotResponse {

    // Lot을 식별하는 고유 ID
    private Long lotId;

    // Lot이 소속된 사업자의 ID
    private Long businessId;

    // Lot에 해당하는 상품의 ID
    private Long productId;

    // Lot을 구분하기 위한 Lot 번호
    private String lotNumber;

    // Lot의 제조일자
    private LocalDate manufacturedDate;

    // Lot의 유통기한
    private LocalDate expiryDate;

    // Lot의 현재 상태
    private String status;

    // Lot의 공급 제한 사유
    private String restrictionReason;

    // Lot 상태가 마지막으로 변경된 일시
    private LocalDateTime statusChangedAt;

    // Lot이 등록된 일시
    private LocalDateTime createdAt;

    // Lot 정보가 마지막으로 수정된 일시
    private LocalDateTime updatedAt;
}