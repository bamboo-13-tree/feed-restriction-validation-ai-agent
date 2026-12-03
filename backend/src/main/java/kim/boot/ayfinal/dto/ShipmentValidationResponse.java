package kim.boot.ayfinal.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class ShipmentValidationResponse {

    private boolean valid;
    private Long shipmentId;
    private int itemCount;
    private String message;
}
