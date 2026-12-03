package kim.boot.ayfinal.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class StockMovementResponse {

    private Long movementId;
    private Long businessId;
    private Long productId;
    private Long lotId;
    private Long shipmentItemId;
    private String movementType;
    private BigDecimal quantityDelta;
    private String idempotencyKey;
    private LocalDateTime occurredAt;
}
