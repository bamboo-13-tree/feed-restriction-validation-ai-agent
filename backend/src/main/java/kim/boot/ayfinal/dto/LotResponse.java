package kim.boot.ayfinal.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class LotResponse {

    private Long lotId;
    private Long businessId;
    private Long productId;
    private String lotNumber;
    private LocalDate manufacturedDate;
    private LocalDate expiryDate;
    private String status;
    private String restrictionReason;
    private LocalDateTime statusChangedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
