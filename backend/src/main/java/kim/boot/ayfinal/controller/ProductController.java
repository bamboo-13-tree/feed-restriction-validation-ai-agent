package kim.boot.ayfinal.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import kim.boot.ayfinal.common.InventoryLock;
import kim.boot.ayfinal.dto.ApiErrorResponse;
import kim.boot.ayfinal.dto.ProductResponse;
import kim.boot.ayfinal.dto.RestrictionRequest;
import kim.boot.ayfinal.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/businesses/{business_id}/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @GetMapping
    public List<ProductResponse> getProducts(
            @PathVariable("business_id") Long businessId
    ) {
        return productService.getProducts(businessId);
    }

    @PostMapping("/{product_id}/restriction")
    public ProductResponse restrictProduct(
            @PathVariable("business_id") Long businessId,
            @PathVariable("product_id") Long productId,
            @RequestBody RestrictionRequest request
    ) {
        synchronized (InventoryLock.LOCK) {
            return productService.restrictProduct(
                    businessId,
                    productId,
                    request
            );
        }
    }

    @PatchMapping("/{product_id}/restriction")
    public ProductResponse updateProductRestrictionReason(
            @PathVariable("business_id") Long businessId,
            @PathVariable("product_id") Long productId,
            @RequestBody RestrictionRequest request
    ) {
        synchronized (InventoryLock.LOCK) {
            return productService.updateProductRestrictionReason(
                    businessId,
                    productId,
                    request
            );
        }
    }

    @DeleteMapping("/{product_id}/restriction")
    public ProductResponse releaseProductRestriction(
            @PathVariable("business_id") Long businessId,
            @PathVariable("product_id") Long productId
    ) {
        synchronized (InventoryLock.LOCK) {
            return productService.releaseProductRestriction(
                    businessId,
                    productId
            );
        }
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ApiErrorResponse handleHttpMessageNotReadableException(
            HttpServletRequest request,
            HttpServletResponse response
    ) {
        return createBadRequestResponse(
                "요청 본문이 없거나 요청 데이터 형식이 올바르지 않습니다.",
                request,
                response
        );
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ApiErrorResponse handleMethodArgumentTypeMismatchException(
            HttpServletRequest request,
            HttpServletResponse response
    ) {
        return createBadRequestResponse(
                "요청 값의 데이터 타입이 올바르지 않습니다.",
                request,
                response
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

    private ApiErrorResponse createBadRequestResponse(
            String message,
            HttpServletRequest request,
            HttpServletResponse response
    ) {
        response.setStatus(400);

        return new ApiErrorResponse(
                LocalDateTime.now(),
                400,
                "Bad Request",
                message,
                request.getRequestURI()
        );
    }
}
