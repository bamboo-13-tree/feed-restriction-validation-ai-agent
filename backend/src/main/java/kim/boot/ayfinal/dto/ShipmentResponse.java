package kim.boot.ayfinal.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class ShipmentResponse {

    private Long shipmentId;
    private Long businessId;
    private Long orderId;
    private String status;
    private LocalDateTime confirmedAt;
    private LocalDateTime createdAt;
}
