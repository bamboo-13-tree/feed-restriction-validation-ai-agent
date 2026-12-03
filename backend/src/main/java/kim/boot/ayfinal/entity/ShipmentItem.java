package kim.boot.ayfinal.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;

import java.math.BigDecimal;

// 모든 필드의 Getter 메서드를 자동 생성
@Getter
// JPA가 관리하는 Entity 클래스임을 지정
@Entity
// Oracle DB의 SHIPMENT_ITEMS 테이블과 매핑
@Table(name = "SHIPMENT_ITEMS")
public class ShipmentItem {

    // 기본키(PK) 지정
    @Id
    // 데이터베이스의 IDENTITY 기능을 사용하여 기본키 자동 생성
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    // 출고 품목 ID 컬럼과 매핑하고 NULL을 허용하지 않음
    @Column(name = "SHIPMENT_ITEM_ID", nullable = false)
    private Long shipmentItemId;

    // 해당 출고 품목이 소속된 출고의 ID(FK)
    @Column(name = "SHIPMENT_ID", nullable = false)
    private Long shipmentId;

    // 출고 대상 주문 품목의 ID(FK)
    @Column(name = "ORDER_ITEM_ID", nullable = false)
    private Long orderItemId;

    // 출고 대상 상품의 ID(FK)
    @Column(name = "PRODUCT_ID", nullable = false)
    private Long productId;

    // 실제 출고에 사용되는 Lot의 ID(FK)
    @Column(name = "LOT_ID", nullable = false)
    private Long lotId;

    // 출고 수량을 저장하며 전체 15자리 중 소수점 이하 3자리 지정
    @Column(name = "QUANTITY", nullable = false, precision = 15, scale = 3)
    private BigDecimal quantity;

    // JPA가 Entity 객체를 생성할 때 사용하는 기본 생성자
    protected ShipmentItem() {
    }
}
