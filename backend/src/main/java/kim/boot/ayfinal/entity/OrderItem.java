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
// Oracle DB의 ORDER_ITEMS 테이블과 매핑
@Table(name = "ORDER_ITEMS")
public class OrderItem {

    // 기본키(PK) 지정
    @Id
    // 데이터베이스의 IDENTITY 기능을 사용하여 기본키 자동 생성
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    // 주문 품목 ID 컬럼과 매핑하고 NULL을 허용하지 않음
    @Column(name = "ORDER_ITEM_ID", nullable = false)
    private Long orderItemId;

    // 해당 주문 품목이 소속된 주문의 ID(FK)
    @Column(name = "ORDER_ID", nullable = false)
    private Long orderId;

    // 주문한 상품의 ID(FK)
    @Column(name = "PRODUCT_ID", nullable = false)
    private Long productId;

    // 주문 수량을 저장하며 전체 15자리 중 소수점 이하 3자리 지정
    @Column(name = "QUANTITY", nullable = false, precision = 15, scale = 3)
    private BigDecimal quantity;

    // 주문 수량의 단위를 저장하며 NULL 불허 및 최대 길이 20 지정
    @Column(name = "UNIT", nullable = false, length = 20)
    private String unit;

    // JPA가 Entity 객체를 생성할 때 사용하는 기본 생성자
    protected OrderItem() {
    }
}
