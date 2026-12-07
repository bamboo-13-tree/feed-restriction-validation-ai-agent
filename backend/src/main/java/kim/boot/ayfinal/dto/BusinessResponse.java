package kim.boot.ayfinal.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;

// 모든 필드의 Getter 메서드를 자동 생성
@Getter
// 모든 필드를 파라미터로 받는 생성자를 자동 생성
@AllArgsConstructor
// 사업자 정보를 API 응답으로 전달하기 위한 DTO
public class BusinessResponse {

    // 사업자를 식별하는 고유 ID
    private Long businessId;

    // 사업자명
    private String businessName;

    // 사업자의 현재 상태
    private String status;

    // 사업자가 등록된 일시
    private LocalDateTime createdAt;
}