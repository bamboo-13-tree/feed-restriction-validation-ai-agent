package kim.boot.ayfinal.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import lombok.Getter;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;

// 모든 필드의 Getter 메서드를 자동 생성
@Getter
// JPA가 관리하는 Entity 클래스임을 지정
@Entity
// Oracle DB의 V_STOCK_BALANCES View와 매핑
@Table(name = "V_STOCK_BALANCES")
// 복합키를 관리할 클래스 지정
@IdClass(StockBalance.StockBalanceId.class)
public class StockBalance {

    // 복합키를 구성하는 첫 번째 필드
    @Id
    // 재고가 소속된 사업자의 ID
    @Column(name = "BUSINESS_ID", nullable = false)
    private Long businessId;

    // 복합키를 구성하는 두 번째 필드
    @Id
    // 재고 대상 상품의 ID
    @Column(name = "PRODUCT_ID", nullable = false)
    private Long productId;

    // 복합키를 구성하는 세 번째 필드
    @Id
    // 재고 대상 Lot의 ID
    @Column(name = "LOT_ID", nullable = false)
    private Long lotId;

    // 재고 증감 수량을 합산한 현재 가용 재고 수량
    @Column(name = "AVAILABLE_QUANTITY")
    private BigDecimal availableQuantity;

    // Lot의 유통기한
    @Column(name = "EXPIRY_DATE", nullable = false)
    private LocalDate expiryDate;

    // 상품의 현재 상태
    @Column(name = "PRODUCT_STATUS", nullable = false, length = 30)
    private String productStatus;

    // Lot의 현재 상태
    @Column(name = "LOT_STATUS", nullable = false, length = 30)
    private String lotStatus;

    // JPA가 Entity 객체를 생성할 때 사용하는 기본 생성자
    protected StockBalance() {
    }

    // 직렬화를 지원하는 복합키 관리 클래스
    public static class StockBalanceId implements Serializable {

        // 복합키를 구성하는 사업자 ID
        private Long businessId;
        // 복합키를 구성하는 상품 ID
        private Long productId;
        // 복합키를 구성하는 Lot ID
        private Long lotId;

        // JPA가 복합키 객체를 생성할 때 사용하는 기본 생성자
        public StockBalanceId() {
        }

        // Object 클래스의 equals 메서드를 재정의
        @Override
        // 두 복합키 객체의 값이 동일한지 비교하는 메서드
        public boolean equals(Object object) {
            // 동일한 객체를 참조하는지 확인
            if (this == object) {
                return true;
            }

            // 비교 대상이 NULL이거나 클래스가 다르면 false 반환
            if (object == null || getClass() != object.getClass()) {
                return false;
            }

            // 비교 대상을 StockBalanceId 타입으로 형변환
            StockBalanceId other = (StockBalanceId) object;

            // NULL 여부를 고려하여 사업자 ID가 서로 다른지 확인
            if (businessId == null ? other.businessId != null
                    : !businessId.equals(other.businessId)) {
                return false;
            }

            // NULL 여부를 고려하여 상품 ID가 서로 다른지 확인
            if (productId == null ? other.productId != null
                    : !productId.equals(other.productId)) {
                return false;
            }

            // NULL 여부를 고려하여 Lot ID가 동일한지 비교한 결과 반환
            return lotId == null ? other.lotId == null
                    : lotId.equals(other.lotId);
        }

        // Object 클래스의 hashCode 메서드를 재정의
        @Override
        // 복합키를 구성하는 세 필드의 값을 기반으로 해시값을 생성하는 메서드
        public int hashCode() {
            // 사업자 ID의 해시값 저장 (null이면 0)
            int result = businessId == null ? 0 : businessId.hashCode();
            // 기존 해시값에 31을 곱하고 상품 ID의 해시값을 더함 (null이면 0)
            result = 31 * result + (productId == null ? 0 : productId.hashCode());
            // 기존 해시값에 31을 곱하고 Lot ID의 해시값을 더함 (null이면 0)
            result = 31 * result + (lotId == null ? 0 : lotId.hashCode());
            // 최종 계산된 해시값 반환
            return result;
        }
    }
}