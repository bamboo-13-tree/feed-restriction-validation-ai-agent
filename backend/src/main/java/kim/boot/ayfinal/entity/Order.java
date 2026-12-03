package kim.boot.ayfinal.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;

import java.time.LocalDate;
import java.time.LocalDateTime;

// 모든 필드의 Getter 메서드를 자동 생성
@Getter
// JPA가 관리하는 Entity 클래스임을 지정
@Entity
// Oracle DB의 ORDERS 테이블과 매핑
@Table(name = "ORDERS")
public class Order {

    // 기본키(PK) 지정
    @Id
    // 데이터베이스의 IDENTITY 기능을 사용하여 기본키 자동 생성
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    // 주문 ID 컬럼과 매핑하고 NULL을 허용하지 않음
    @Column(name = "ORDER_ID", nullable = false)
    private Long orderId;

    // 주문이 소속된 사업자의 ID(FK)
    @Column(name = "BUSINESS_ID", nullable = false)
    private Long businessId;

    // 주문일자를 저장하며 NULL을 허용하지 않음
    @Column(name = "ORDER_DATE", nullable = false)
    private LocalDate orderDate;

    // 주문 상태(CREATED, READY, CANCELLED, COMPLETED)를 저장
    @Column(name = "STATUS", nullable = false, length = 30)
    private String status;

    // 주문이 최초 등록된 일시
    @Column(name = "CREATED_AT", nullable = false)
    private LocalDateTime createdAt;

    // JPA가 Entity 객체를 생성할 때 사용하는 기본 생성자
    protected Order() {
    }

    // 출고 확정 시 주문을 완료 상태로 변경하는 메서드
    public void completeOrder() {
        // 주문 상태를 완료 상태로 변경
        this.status = "COMPLETED";
    }
}
