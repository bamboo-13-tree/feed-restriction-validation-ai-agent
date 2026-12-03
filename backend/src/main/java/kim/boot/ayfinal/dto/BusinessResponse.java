package kim.boot.ayfinal.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class BusinessResponse {

    private Long businessId;
    private String businessName;
    private String status;
    private LocalDateTime createdAt;
}
