package kim.boot.ayfinal.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import tools.jackson.databind.JsonNode;

// 모든 필드의 Getter 메서드를 자동 생성
@Getter
// 모든 필드의 Setter 메서드를 자동 생성
@Setter
// 파라미터가 없는 기본 생성자를 자동 생성
@NoArgsConstructor
// 상품 또는 Lot의 공급 제한 요청 데이터를 전달받기 위한 DTO
public class RestrictionRequest {

    // 요청받은 공급 제한 사유의 JSON 값과 자료형을 확인하기 위한 필드
    private JsonNode restrictionReason;
}