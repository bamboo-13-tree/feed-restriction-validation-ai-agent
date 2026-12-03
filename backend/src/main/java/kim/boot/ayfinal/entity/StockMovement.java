package kim.boot.ayfinal.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

// 모든 필드의 Getter 메서드를 자동 생성
@Getter
// JPA가 관리하는 Entity 클래스임을 지정
@Entity
// Oracle DB의 STOCK_MOVEMENTS 테이블과 매핑
@Table(name = "STOCK_MOVEMENTS")
public class StockMovement {

    // 기본키(PK) 지정
    @Id
    // 데이터베이스의 IDENTITY 기능을 사용하여 기본키 자동 생성
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    // 재고 이동 ID 컬럼과 매핑하고 NULL을 허용하지 않음
    @Column(name = "MOVEMENT_ID", nullable = false)
    private Long movementId;

    // 재고 이동이 발생한 사업자의 ID(FK)
    @Column(name = "BUSINESS_ID", nullable = false)
    private Long businessId;

    // 재고 이동 대상 상품의 ID(FK)
    @Column(name = "PRODUCT_ID", nullable = false)
    private Long productId;

    // 재고 이동 대상 Lot의 ID(FK)
    @Column(name = "LOT_ID", nullable = false)
    private Long lotId;

    // 재고 이동과 연결된 출고 품목의 ID(FK)이며 NULL을 허용
    @Column(name = "SHIPMENT_ITEM_ID")
    private Long shipmentItemId;

    // 재고 이동 유형(IN, OUT, ADJUST)을 저장
    @Column(name = "MOVEMENT_TYPE", nullable = false, length = 20)
    private String movementType;

    // 재고 증감 수량을 저장하며 전체 15자리 중 소수점 이하 3자리 지정
    @Column(name = "QUANTITY_DELTA", nullable = false, precision = 15, scale = 3)
    private BigDecimal quantityDelta;

    // 재고 이동의 중복 처리를 방지하기 위한 멱등성 키
    @Column(name = "IDEMPOTENCY_KEY", nullable = false, length = 100)
    private String idempotencyKey;

    // 재고 이동이 발생한 일시
    @Column(name = "OCCURRED_AT", nullable = false)
    private LocalDateTime occurredAt;

    // JPA가 Entity 객체를 생성할 때 사용하는 기본 생성자
    protected StockMovement() {
    }

    // 출고 확정 시 재고 차감 이력을 생성하기 위한 생성자
    public StockMovement(
            Long businessId,
            Long productId,
            Long lotId,
            Long shipmentItemId,
            BigDecimal quantityDelta,
            String idempotencyKey,
            LocalDateTime occurredAt
    ) {
        // 재고 이동이 발생한 사업자 ID 저장
        this.businessId = businessId;
        // 재고 이동 대상 상품 ID 저장
        this.productId = productId;
        // 재고 이동 대상 Lot ID 저장
        this.lotId = lotId;
        // 재고 이동과 연결된 출고 품목 ID 저장
        this.shipmentItemId = shipmentItemId;
        // 재고 이동 유형을 출고(OUT)로 지정
        this.movementType = "OUT";
        // Service에서 계산한 재고 차감 수량(음수) 저장
        this.quantityDelta = quantityDelta;
        // 중복 출고 처리를 방지하기 위한 멱등성 키 저장
        this.idempotencyKey = idempotencyKey;
        // 재고 이동 발생 일시 저장
        this.occurredAt = occurredAt;
    }
}