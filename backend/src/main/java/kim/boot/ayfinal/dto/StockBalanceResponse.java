package kim.boot.ayfinal.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@AllArgsConstructor
public class StockBalanceResponse {

    private Long businessId;
    private Long productId;
    private Long lotId;
    private BigDecimal availableQuantity;
    private LocalDate expiryDate;
    private String productStatus;
    private String lotStatus;
}
