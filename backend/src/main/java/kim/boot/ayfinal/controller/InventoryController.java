package kim.boot.ayfinal.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import kim.boot.ayfinal.dto.ApiErrorResponse;
import kim.boot.ayfinal.dto.StockBalanceResponse;
import kim.boot.ayfinal.dto.StockMovementResponse;
import kim.boot.ayfinal.service.InventoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/businesses/{business_id}")
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryService inventoryService;

    @GetMapping("/stock-balances")
    public List<StockBalanceResponse> getStockBalances(
            @PathVariable("business_id") Long businessId
    ) {
        return inventoryService.getStockBalances(businessId);
    }

    @GetMapping("/stock-movements")
    public List<StockMovementResponse> getStockMovements(
            @PathVariable("business_id") Long businessId
    ) {
        return inventoryService.getStockMovements(businessId);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ApiErrorResponse handleMethodArgumentTypeMismatchException(
            HttpServletRequest request,
            HttpServletResponse response
    ) {
        response.setStatus(400);

        return new ApiErrorResponse(
                LocalDateTime.now(),
                400,
                "Bad Request",
                "요청 값의 데이터 타입이 올바르지 않습니다.",
                request.getRequestURI()
        );
    }

    @ExceptionHandler(RuntimeException.class)
    public ApiErrorResponse handleRuntimeException(
            RuntimeException exception,
            HttpServletRequest request,
            HttpServletResponse response
    ) {
        String exceptionMessage = exception.getMessage();
        int status;
        String error;
        String message;

        if (exceptionMessage != null
                && exceptionMessage.startsWith("BAD_REQUEST|")) {
            status = 400;
            error = "Bad Request";
            message = exceptionMessage.substring("BAD_REQUEST|".length());
        } else if (exceptionMessage != null
                && exceptionMessage.startsWith("NOT_FOUND|")) {
            status = 404;
            error = "Not Found";
            message = exceptionMessage.substring("NOT_FOUND|".length());
        } else if (exceptionMessage != null
                && exceptionMessage.startsWith("CONFLICT|")) {
            status = 409;
            error = "Conflict";
            message = exceptionMessage.substring("CONFLICT|".length());
        } else {
            status = 500;
            error = "Internal Server Error";
            message = "서버 내부 오류가 발생했습니다.";
        }

        response.setStatus(status);

        return new ApiErrorResponse(
                LocalDateTime.now(),
                status,
                error,
                message,
                request.getRequestURI()
        );
    }
}
