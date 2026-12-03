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
// Oracle DB의 LOTS 테이블과 매핑
@Table(name = "LOTS")
public class Lot {

    // 기본키(PK) 지정
    @Id
    // 데이터베이스의 IDENTITY 기능을 사용하여 기본키 자동 생성
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    // Lot ID 컬럼과 매핑하고 NULL을 허용하지 않음
    @Column(name = "LOT_ID", nullable = false)
    private Long lotId;

    // Lot이 소속된 사업자의 ID(FK)
    @Column(name = "BUSINESS_ID", nullable = false)
    private Long businessId;

    // Lot에 해당하는 상품의 ID(FK)
    @Column(name = "PRODUCT_ID", nullable = false)
    private Long productId;

    // Lot 번호 컬럼과 매핑하고 NULL 불허 및 최대 길이 60 지정
    @Column(name = "LOT_NUMBER", nullable = false, length = 60)
    private String lotNumber;

    // Lot의 제조일자를 저장하며 NULL을 허용
    @Column(name = "MANUFACTURED_DATE")
    private LocalDate manufacturedDate;

    // Lot의 유통기한을 저장하며 NULL을 허용하지 않음
    @Column(name = "EXPIRY_DATE", nullable = false)
    private LocalDate expiryDate;

    // Lot 상태(AVAILABLE, SUPPLY_RESTRICTED, EXPIRED, EXHAUSTED)를 저장
    @Column(name = "STATUS", nullable = false, length = 30)
    private String status;

    // 공급 제한 사유를 저장하며 NULL을 허용
    @Column(name = "RESTRICTION_REASON", length = 255)
    private String restrictionReason;

    // Lot 상태가 마지막으로 변경된 일시
    @Column(name = "STATUS_CHANGED_AT", nullable = false)
    private LocalDateTime statusChangedAt;

    // Lot이 최초 등록된 일시
    @Column(name = "CREATED_AT", nullable = false)
    private LocalDateTime createdAt;

    // Lot 정보가 마지막으로 수정된 일시
    @Column(name = "UPDATED_AT")
    private LocalDateTime updatedAt;

    // JPA가 Entity 객체를 생성할 때 사용하는 기본 생성자
    protected Lot() {
    }

    // Lot의 공급 제한 상태 및 사유를 등록하는 메서드
    public void restrictSupply(String restrictionReason, LocalDateTime changedAt) {
        // Lot 상태를 공급 제한 상태로 변경
        this.status = "SUPPLY_RESTRICTED";
        // 전달받은 공급 제한 사유 저장
        this.restrictionReason = restrictionReason;
        // 상태 변경 일시 갱신
        this.statusChangedAt = changedAt;
        // 최종 수정 일시 갱신
        this.updatedAt = changedAt;
    }

    // 기존 공급 제한 사유를 변경하는 메서드
    public void changeRestrictionReason(String restrictionReason, LocalDateTime changedAt) {
        // 기존 공급 제한 사유를 새로운 사유로 변경
        this.restrictionReason = restrictionReason;
        // Lot 상태는 변경하지 않으므로 최종 수정 일시만 갱신
        this.updatedAt = changedAt;
    }

    // Lot의 공급 제한을 해제하는 메서드
    public void releaseSupplyRestriction(LocalDateTime changedAt) {
        // Lot 상태를 공급 가능한 상태로 변경
        this.status = "AVAILABLE";
        // 기존 공급 제한 사유 초기화
        this.restrictionReason = null;
        // 상태 변경 일시 갱신
        this.statusChangedAt = changedAt;
        // 최종 수정 일시 갱신
        this.updatedAt = changedAt;
    }
}
