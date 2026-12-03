package kim.boot.ayfinal.service;

import kim.boot.ayfinal.dto.ProductResponse;
import kim.boot.ayfinal.dto.RestrictionRequest;
import kim.boot.ayfinal.entity.Product;
import kim.boot.ayfinal.repository.BusinessRepository;
import kim.boot.ayfinal.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final BusinessRepository businessRepository;
    private final ProductRepository productRepository;

    @Transactional(readOnly = true)
    public List<ProductResponse> getProducts(Long businessId) {
        validateBusinessId(businessId);
        validateBusinessExists(businessId);

        List<Product> products =
                productRepository.findAllByBusinessIdOrderByProductIdAsc(
                        businessId
                );
        List<ProductResponse> responses = new ArrayList<>();

        for (Product product : products) {
            responses.add(toProductResponse(product));
        }

        return responses;
    }

    @Transactional
    public ProductResponse restrictProduct(
            Long businessId,
            Long productId,
            RestrictionRequest request
    ) {
        Product product = getProductForChange(businessId, productId);
        String restrictionReason = validateRestrictionReason(request);

        if (!"ACTIVE".equals(product.getStatus())) {
            throw new RuntimeException(
                    "CONFLICT|ACTIVE 상태인 상품만 공급 제한할 수 있습니다."
            );
        }

        LocalDateTime changedAt = LocalDateTime.now();
        product.restrictSupply(restrictionReason, changedAt);

        return toProductResponse(product);
    }

    @Transactional
    public ProductResponse updateProductRestrictionReason(
            Long businessId,
            Long productId,
            RestrictionRequest request
    ) {
        Product product = getProductForChange(businessId, productId);
        String restrictionReason = validateRestrictionReason(request);

        validateProductRestricted(product);

        LocalDateTime changedAt = LocalDateTime.now();
        product.changeRestrictionReason(restrictionReason, changedAt);

        return toProductResponse(product);
    }

    @Transactional
    public ProductResponse releaseProductRestriction(
            Long businessId,
            Long productId
    ) {
        Product product = getProductForChange(businessId, productId);

        validateProductRestricted(product);

        LocalDateTime changedAt = LocalDateTime.now();
        product.releaseSupplyRestriction(changedAt);

        return toProductResponse(product);
    }

    private Product getProductForChange(Long businessId, Long productId) {
        validateBusinessId(businessId);
        validateProductId(productId);
        validateBusinessExists(businessId);

        Product product = productRepository.findByProductId(productId);

        if (product == null) {
            throw new RuntimeException("NOT_FOUND|상품을 찾을 수 없습니다.");
        }

        if (!businessId.equals(product.getBusinessId())) {
            throw new RuntimeException(
                    "CONFLICT|상품이 선택한 사업자에 속하지 않습니다."
            );
        }

        return product;
    }

    private void validateBusinessId(Long businessId) {
        if (businessId == null || businessId <= 0) {
            throw new RuntimeException(
                    "BAD_REQUEST|사업자 ID가 올바르지 않습니다."
            );
        }
    }

    private void validateProductId(Long productId) {
        if (productId == null || productId <= 0) {
            throw new RuntimeException(
                    "BAD_REQUEST|상품 ID가 올바르지 않습니다."
            );
        }
    }

    private void validateBusinessExists(Long businessId) {
        if (!businessRepository.existsById(businessId)) {
            throw new RuntimeException("NOT_FOUND|사업자를 찾을 수 없습니다.");
        }
    }

    private String validateRestrictionReason(RestrictionRequest request) {
        if (request == null || request.getRestrictionReason() == null
                || request.getRestrictionReason().isNull()) {
            throw new RuntimeException("BAD_REQUEST|제한 사유를 입력해 주세요.");
        }

        if (!request.getRestrictionReason().isTextual()) {
            throw new RuntimeException(
                    "BAD_REQUEST|제한 사유의 데이터 타입이 올바르지 않습니다."
            );
        }

        String restrictionReason = request.getRestrictionReason().textValue();

        if (restrictionReason.isBlank()) {
            throw new RuntimeException("BAD_REQUEST|제한 사유를 입력해 주세요.");
        }

        if (restrictionReason.getBytes(StandardCharsets.UTF_8).length > 255) {
            throw new RuntimeException(
                    "BAD_REQUEST|제한 사유는 255바이트를 초과할 수 없습니다."
            );
        }

        return restrictionReason;
    }

    private void validateProductRestricted(Product product) {
        if (!"SUPPLY_RESTRICTED".equals(product.getStatus())) {
            throw new RuntimeException(
                    "CONFLICT|SUPPLY_RESTRICTED 상태인 상품만 변경할 수 있습니다."
            );
        }
    }

    private ProductResponse toProductResponse(Product product) {
        return new ProductResponse(
                product.getProductId(),
                product.getBusinessId(),
                product.getProductName(),
                product.getProductCode(),
                product.getStatus(),
                product.getRestrictionReason(),
                product.getStatusChangedAt(),
                product.getCreatedAt(),
                product.getUpdatedAt()
        );
    }
}
