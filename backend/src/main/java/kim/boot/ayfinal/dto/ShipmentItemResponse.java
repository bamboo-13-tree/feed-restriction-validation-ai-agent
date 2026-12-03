package kim.boot.ayfinal.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@AllArgsConstructor
public class ShipmentItemResponse {

    private Long shipmentItemId;
    private Long shipmentId;
    private Long orderItemId;
    private Long productId;
    private Long lotId;
    private BigDecimal quantity;
}
