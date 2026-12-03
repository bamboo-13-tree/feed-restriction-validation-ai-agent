package kim.boot.ayfinal.service;

import kim.boot.ayfinal.dto.ShipmentItemResponse;
import kim.boot.ayfinal.dto.ShipmentResponse;
import kim.boot.ayfinal.dto.ShipmentValidationResponse;
import kim.boot.ayfinal.entity.Lot;
import kim.boot.ayfinal.entity.Order;
import kim.boot.ayfinal.entity.OrderItem;
import kim.boot.ayfinal.entity.Product;
import kim.boot.ayfinal.entity.Shipment;
import kim.boot.ayfinal.entity.ShipmentItem;
import kim.boot.ayfinal.entity.StockBalance;
import kim.boot.ayfinal.entity.StockMovement;
import kim.boot.ayfinal.repository.BusinessRepository;
import kim.boot.ayfinal.repository.LotRepository;
import kim.boot.ayfinal.repository.OrderItemRepository;
import kim.boot.ayfinal.repository.OrderRepository;
import kim.boot.ayfinal.repository.ProductRepository;
import kim.boot.ayfinal.repository.ShipmentItemRepository;
import kim.boot.ayfinal.repository.ShipmentRepository;
import kim.boot.ayfinal.repository.StockBalanceRepository;
import kim.boot.ayfinal.repository.StockMovementRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ShipmentService {

    private final BusinessRepository businessRepository;
    private final ProductRepository productRepository;
    private final LotRepository lotRepository;
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final ShipmentRepository shipmentRepository;
    private final ShipmentItemRepository shipmentItemRepository;
    private final StockBalanceRepository stockBalanceRepository;
    private final StockMovementRepository stockMovementRepository;

    @Transactional(readOnly = true)
    public List<ShipmentResponse> getShipments(Long businessId) {
        validateBusinessId(businessId);
        validateBusinessExists(businessId);

        List<Shipment> shipments =
                shipmentRepository
                        .findAllByBusinessIdOrderByCreatedAtDescShipmentIdDesc(
                                businessId
                        );
        List<ShipmentResponse> responses = new ArrayList<>();

        for (Shipment shipment : shipments) {
            responses.add(toShipmentResponse(shipment));
        }

        return responses;
    }

    @Transactional(readOnly = true)
    public ShipmentResponse getShipment(Long businessId, Long shipmentId) {
        Shipment shipment = getShipmentForBusiness(businessId, shipmentId);
        return toShipmentResponse(shipment);
    }

    @Transactional(readOnly = true)
    public List<ShipmentItemResponse> getShipmentItems(
            Long businessId,
            Long shipmentId
    ) {
        getShipmentForBusiness(businessId, shipmentId);

        List<ShipmentItem> shipmentItems =
                shipmentItemRepository
                        .findAllByShipmentIdOrderByShipmentItemIdAsc(
                                shipmentId
                        );
        List<ShipmentItemResponse> responses = new ArrayList<>();

        for (ShipmentItem shipmentItem : shipmentItems) {
            responses.add(toShipmentItemResponse(shipmentItem));
        }

        return responses;
    }

    @Transactional(readOnly = true)
    public ShipmentValidationResponse validateShipment(
            Long businessId,
            Long shipmentId
    ) {
        Shipment shipment = getShipmentForBusiness(businessId, shipmentId);
        Order order = orderRepository.findByOrderId(shipment.getOrderId());
        List<ShipmentItem> shipmentItems =
                shipmentItemRepository
                        .findAllByShipmentIdOrderByShipmentItemIdAsc(
                                shipmentId
                        );

        validateShipmentData(businessId, shipment, order, shipmentItems);

        return new ShipmentValidationResponse(
                true,
                shipmentId,
                shipmentItems.size(),
                "출고 사전 검증을 통과했습니다."
        );
    }

    @Transactional
    public ShipmentResponse confirmShipment(
            Long businessId,
            Long shipmentId
    ) {
        Shipment shipment = getShipmentForBusiness(businessId, shipmentId);

        if ("CONFIRMED".equals(shipment.getStatus())) {
            return toShipmentResponse(shipment);
        }

        if (!"READY".equals(shipment.getStatus())) {
            throw new RuntimeException(
                    "CONFLICT|READY 상태인 출고만 확정할 수 있습니다."
            );
        }

        Order order = orderRepository.findByOrderId(shipment.getOrderId());
        List<ShipmentItem> shipmentItems =
                shipmentItemRepository
                        .findAllByShipmentIdOrderByShipmentItemIdAsc(
                                shipmentId
                        );

        validateShipmentData(businessId, shipment, order, shipmentItems);
        validateIdempotencyKeys(shipmentId, shipmentItems);

        LocalDateTime confirmedAt = LocalDateTime.now();

        for (ShipmentItem shipmentItem : shipmentItems) {
            String idempotencyKey = createIdempotencyKey(
                    shipmentId,
                    shipmentItem.getShipmentItemId()
            );
            BigDecimal quantityDelta = shipmentItem.getQuantity().negate();
            StockMovement stockMovement = new StockMovement(
                    businessId,
                    shipmentItem.getProductId(),
                    shipmentItem.getLotId(),
                    shipmentItem.getShipmentItemId(),
                    quantityDelta,
                    idempotencyKey,
                    confirmedAt
            );

            stockMovementRepository.save(stockMovement);
        }

        order.completeOrder();
        shipment.confirmShipment(confirmedAt);

        return toShipmentResponse(shipment);
    }

    private Shipment getShipmentForBusiness(
            Long businessId,
            Long shipmentId
    ) {
        validateBusinessId(businessId);
        validateShipmentId(shipmentId);
        validateBusinessExists(businessId);

        Shipment shipment = shipmentRepository.findByShipmentId(shipmentId);

        if (shipment == null) {
            throw new RuntimeException("NOT_FOUND|출고를 찾을 수 없습니다.");
        }

        if (!businessId.equals(shipment.getBusinessId())) {
            throw new RuntimeException(
                    "CONFLICT|출고가 선택한 사업자에 속하지 않습니다."
            );
        }

        return shipment;
    }

    private void validateShipmentData(
            Long businessId,
            Shipment shipment,
            Order order,
            List<ShipmentItem> shipmentItems
    ) {
        if (!"READY".equals(shipment.getStatus())) {
            throw new RuntimeException(
                    "CONFLICT|READY 상태인 출고만 검증할 수 있습니다."
            );
        }

        if (order == null) {
            throw new RuntimeException(
                    "CONFLICT|출고에 연결된 주문을 찾을 수 없습니다."
            );
        }

        if (!businessId.equals(order.getBusinessId())) {
            throw new RuntimeException(
                    "CONFLICT|주문과 출고의 사업자가 일치하지 않습니다."
            );
        }

        if (!"READY".equals(order.getStatus())) {
            throw new RuntimeException(
                    "CONFLICT|READY 상태인 주문만 출고할 수 있습니다."
            );
        }

        if (shipmentItems.isEmpty()) {
            throw new RuntimeException("CONFLICT|출고 상세 항목이 없습니다.");
        }

        for (ShipmentItem shipmentItem : shipmentItems) {
            validateShipmentItem(businessId, shipment, order, shipmentItem);
        }

        validateOrderItemQuantities(order, shipmentItems);
        validateLotStockQuantities(businessId, shipmentItems);
    }

    private void validateShipmentItem(
            Long businessId,
            Shipment shipment,
            Order order,
            ShipmentItem shipmentItem
    ) {
        if (!shipment.getShipmentId().equals(shipmentItem.getShipmentId())) {
            throw new RuntimeException(
                    "CONFLICT|출고 상세가 해당 출고에 속하지 않습니다."
            );
        }

        if (shipmentItem.getQuantity() == null
                || shipmentItem.getQuantity().compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException(
                    "CONFLICT|출고 수량은 0보다 커야 합니다."
            );
        }

        OrderItem orderItem = orderItemRepository.findByOrderItemId(
                shipmentItem.getOrderItemId()
        );

        if (orderItem == null) {
            throw new RuntimeException(
                    "CONFLICT|출고 상세에 연결된 주문 상세를 찾을 수 없습니다."
            );
        }

        if (!order.getOrderId().equals(orderItem.getOrderId())) {
            throw new RuntimeException(
                    "CONFLICT|주문 상세가 출고의 주문에 속하지 않습니다."
            );
        }

        if (!orderItem.getProductId().equals(shipmentItem.getProductId())) {
            throw new RuntimeException(
                    "CONFLICT|주문 상세와 출고 상세의 상품이 일치하지 않습니다."
            );
        }

        Product product = productRepository.findByProductId(
                shipmentItem.getProductId()
        );

        if (product == null) {
            throw new RuntimeException(
                    "CONFLICT|출고 상세에 연결된 상품을 찾을 수 없습니다."
            );
        }

        if (!businessId.equals(product.getBusinessId())) {
            throw new RuntimeException(
                    "CONFLICT|상품과 출고의 사업자가 일치하지 않습니다."
            );
        }

        if (!"ACTIVE".equals(product.getStatus())) {
            throw new RuntimeException(
                    "CONFLICT|ACTIVE 상태인 상품만 출고할 수 있습니다."
            );
        }

        Lot lot = lotRepository.findByLotId(shipmentItem.getLotId());

        if (lot == null) {
            throw new RuntimeException(
                    "CONFLICT|출고 상세에 연결된 Lot을 찾을 수 없습니다."
            );
        }

        if (!businessId.equals(lot.getBusinessId())) {
            throw new RuntimeException(
                    "CONFLICT|Lot과 출고의 사업자가 일치하지 않습니다."
            );
        }

        if (!shipmentItem.getProductId().equals(lot.getProductId())) {
            throw new RuntimeException(
                    "CONFLICT|Lot과 출고 상세의 상품이 일치하지 않습니다."
            );
        }

        if (!"AVAILABLE".equals(lot.getStatus())) {
            throw new RuntimeException(
                    "CONFLICT|AVAILABLE 상태인 Lot만 출고할 수 있습니다."
            );
        }

        if (lot.getExpiryDate().isBefore(LocalDate.now())) {
            throw new RuntimeException(
                    "CONFLICT|유통기한이 지난 Lot은 출고할 수 없습니다."
            );
        }

        StockBalance stockBalance =
                stockBalanceRepository.findByBusinessIdAndProductIdAndLotId(
                        businessId,
                        shipmentItem.getProductId(),
                        shipmentItem.getLotId()
                );

        if (stockBalance == null) {
            throw new RuntimeException(
                    "CONFLICT|출고 대상 Lot의 가용 재고를 찾을 수 없습니다."
            );
        }

        if (!businessId.equals(stockBalance.getBusinessId())
                || !shipmentItem.getProductId().equals(
                        stockBalance.getProductId()
                )
                || !shipmentItem.getLotId().equals(stockBalance.getLotId())) {
            throw new RuntimeException(
                    "CONFLICT|재고와 출고 상세의 참조 정보가 일치하지 않습니다."
            );
        }
    }

    private void validateOrderItemQuantities(
            Order order,
            List<ShipmentItem> shipmentItems
    ) {
        List<OrderItem> orderItems =
                orderItemRepository.findAllByOrderIdOrderByOrderItemIdAsc(
                        order.getOrderId()
                );

        for (OrderItem orderItem : orderItems) {
            BigDecimal allocatedQuantity = BigDecimal.ZERO;

            for (ShipmentItem shipmentItem : shipmentItems) {
                if (orderItem.getOrderItemId().equals(
                        shipmentItem.getOrderItemId()
                )) {
                    allocatedQuantity = allocatedQuantity.add(
                            shipmentItem.getQuantity()
                    );
                }
            }

            if (orderItem.getQuantity() == null
                    || orderItem.getQuantity().compareTo(allocatedQuantity) != 0) {
                throw new RuntimeException(
                        "CONFLICT|주문 수량과 출고 할당 수량이 일치하지 않습니다."
                );
            }
        }
    }

    private void validateLotStockQuantities(
            Long businessId,
            List<ShipmentItem> shipmentItems
    ) {
        for (int itemIndex = 0; itemIndex < shipmentItems.size(); itemIndex++) {
            ShipmentItem currentItem = shipmentItems.get(itemIndex);
            boolean alreadyChecked = false;

            for (int previousIndex = 0;
                    previousIndex < itemIndex;
                    previousIndex++) {
                ShipmentItem previousItem = shipmentItems.get(previousIndex);

                if (currentItem.getProductId().equals(previousItem.getProductId())
                        && currentItem.getLotId().equals(previousItem.getLotId())) {
                    alreadyChecked = true;
                    break;
                }
            }

            if (!alreadyChecked) {
                BigDecimal requiredQuantity = BigDecimal.ZERO;

                for (ShipmentItem shipmentItem : shipmentItems) {
                    if (currentItem.getProductId().equals(
                            shipmentItem.getProductId()
                    ) && currentItem.getLotId().equals(
                            shipmentItem.getLotId()
                    )) {
                        requiredQuantity = requiredQuantity.add(
                                shipmentItem.getQuantity()
                        );
                    }
                }

                StockBalance stockBalance = stockBalanceRepository
                        .findByBusinessIdAndProductIdAndLotId(
                                businessId,
                                currentItem.getProductId(),
                                currentItem.getLotId()
                        );

                if (stockBalance == null
                        || stockBalance.getAvailableQuantity() == null) {
                    throw new RuntimeException(
                            "CONFLICT|출고 대상 Lot의 가용 재고를 찾을 수 없습니다."
                    );
                }

                if (stockBalance.getAvailableQuantity().compareTo(
                        requiredQuantity
                ) < 0) {
                    throw new RuntimeException(
                            "CONFLICT|Lot의 가용 재고가 부족합니다."
                    );
                }
            }
        }
    }

    private void validateIdempotencyKeys(
            Long shipmentId,
            List<ShipmentItem> shipmentItems
    ) {
        for (ShipmentItem shipmentItem : shipmentItems) {
            String idempotencyKey = createIdempotencyKey(
                    shipmentId,
                    shipmentItem.getShipmentItemId()
            );

            if (stockMovementRepository.existsByIdempotencyKey(
                    idempotencyKey
            )) {
                throw new RuntimeException(
                        "CONFLICT|이미 존재하는 출고 재고 이동 기록입니다."
                );
            }
        }
    }

    private String createIdempotencyKey(
            Long shipmentId,
            Long shipmentItemId
    ) {
        return "SHIPMENT_OUT:" + shipmentId + ":" + shipmentItemId;
    }

    private void validateBusinessId(Long businessId) {
        if (businessId == null || businessId <= 0) {
            throw new RuntimeException(
                    "BAD_REQUEST|사업자 ID가 올바르지 않습니다."
            );
        }
    }

    private void validateShipmentId(Long shipmentId) {
        if (shipmentId == null || shipmentId <= 0) {
            throw new RuntimeException(
                    "BAD_REQUEST|출고 ID가 올바르지 않습니다."
            );
        }
    }

    private void validateBusinessExists(Long businessId) {
        if (!businessRepository.existsById(businessId)) {
            throw new RuntimeException("NOT_FOUND|사업자를 찾을 수 없습니다.");
        }
    }

    private ShipmentResponse toShipmentResponse(Shipment shipment) {
        return new ShipmentResponse(
                shipment.getShipmentId(),
                shipment.getBusinessId(),
                shipment.getOrderId(),
                shipment.getStatus(),
                shipment.getConfirmedAt(),
                shipment.getCreatedAt()
        );
    }

    private ShipmentItemResponse toShipmentItemResponse(
            ShipmentItem shipmentItem
    ) {
        return new ShipmentItemResponse(
                shipmentItem.getShipmentItemId(),
                shipmentItem.getShipmentId(),
                shipmentItem.getOrderItemId(),
                shipmentItem.getProductId(),
                shipmentItem.getLotId(),
                shipmentItem.getQuantity()
        );
    }
}
