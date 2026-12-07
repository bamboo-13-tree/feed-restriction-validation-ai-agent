package kim.boot.ayfinal.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;

// 모든 필드의 Getter 메서드를 자동 생성
@Getter
// 모든 필드를 파라미터로 받는 생성자를 자동 생성
@AllArgsConstructor
// API 요청 처리 중 발생한 오류 정보를 응답하기 위한 DTO
public class ApiErrorResponse {

    // 오류가 발생한 일시
    private LocalDateTime timestamp;

    // HTTP 상태 코드
    private int status;

    // HTTP 오류 이름
    private String error;

    // 오류에 대한 상세 메시지
    private String message;

    // 오류가 발생한 요청 경로
    private String path;
}
