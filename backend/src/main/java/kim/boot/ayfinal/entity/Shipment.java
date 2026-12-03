package kim.boot.ayfinal.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;

import java.time.LocalDateTime;

// 모든 필드의 Getter 메서드를 자동 생성
@Getter
// JPA가 관리하는 Entity 클래스임을 지정
@Entity
// Oracle DB의 SHIPMENTS 테이블과 매핑
@Table(name = "SHIPMENTS")
public class Shipment {

    // 기본키(PK) 지정
    @Id
    // 데이터베이스의 IDENTITY 기능을 사용하여 기본키 자동 생성
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    // 출고 ID 컬럼과 매핑하고 NULL을 허용하지 않음
    @Column(name = "SHIPMENT_ID", nullable = false)
    private Long shipmentId;

    // 출고가 소속된 사업자의 ID(FK)
    @Column(name = "BUSINESS_ID", nullable = false)
    private Long businessId;

    // 출고 대상 주문의 ID(FK)
    @Column(name = "ORDER_ID", nullable = false)
    private Long orderId;

    // 출고 상태(READY, CONFIRMED, CANCELLED)를 저장
    @Column(name = "STATUS", nullable = false, length = 30)
    private String status;

    // 출고 확정 일시를 저장하며 확정 전에는 NULL을 허용
    @Column(name = "CONFIRMED_AT")
    private LocalDateTime confirmedAt;

    // 출고 정보가 최초 등록된 일시
    @Column(name = "CREATED_AT", nullable = false)
    private LocalDateTime createdAt;

    // JPA가 Entity 객체를 생성할 때 사용하는 기본 생성자
    protected Shipment() {
    }

    // 출고 상태와 확정 일시를 변경하는 메서드
    public void confirmShipment(LocalDateTime confirmedAt) {
        // 출고 상태를 확정 상태로 변경
        this.status = "CONFIRMED";
        // 전달받은 출고 확정 일시 저장
        this.confirmedAt = confirmedAt;
    }
}
