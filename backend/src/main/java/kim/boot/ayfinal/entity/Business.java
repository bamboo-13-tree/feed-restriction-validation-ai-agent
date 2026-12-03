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
// Oracle DB의 BUSINESSES 테이블과 매핑
@Table(name = "BUSINESSES")
public class Business {

    // 기본키(PK) 지정
    @Id
    // 데이터베이스의 IDENTITY 기능을 사용하여 기본키 자동 생성
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    // BUSINESS_ID 컬럼과 매핑하고 NULL을 허용하지 않음
    @Column(name = "BUSINESS_ID", nullable = false)
    private Long businessId;

    // 사업자명 컬럼과 매핑하고 NULL 불허 및 최대 길이 100 지정
    @Column(name = "BUSINESS_NAME", nullable = false, length = 100)
    private String businessName;

    // 사업자 상태 컬럼과 매핑하고 NULL 불허 및 최대 길이 20 지정
    @Column(name = "STATUS", nullable = false, length = 20)
    private String status;

    // 사업자 등록 일시 컬럼과 매핑하고 NULL을 허용하지 않음
    @Column(name = "CREATED_AT", nullable = false)
    private LocalDateTime createdAt;

    // JPA가 Entity 객체를 생성할 때 사용하는 기본 생성자
    protected Business() {
    }
}
