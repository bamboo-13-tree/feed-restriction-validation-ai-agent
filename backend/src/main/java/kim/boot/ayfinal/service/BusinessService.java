package kim.boot.ayfinal.service;

import kim.boot.ayfinal.dto.BusinessResponse;
import kim.boot.ayfinal.entity.Business;
import kim.boot.ayfinal.repository.BusinessRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

// 비즈니스 로직을 처리하는 Service 클래스로 등록
@Service
// final 필드를 파라미터로 받는 생성자를 자동 생성하여 의존성을 주입
@RequiredArgsConstructor
// 사업자 조회와 관련된 비즈니스 로직을 처리하는 Service
public class BusinessService {

    // 사업자 데이터에 접근하기 위한 Repository
    private final BusinessRepository businessRepository;

    // 데이터를 변경하지 않는 읽기 전용 트랜잭션으로 실행
    @Transactional(readOnly = true)
    // 전체 사업자 목록을 조회하여 응답 DTO 목록으로 반환
    public List<BusinessResponse> getBusinesses() {
        // 전체 사업자를 businessId 기준 오름차순으로 조회
        List<Business> businesses =
                businessRepository.findAllByOrderByBusinessIdAsc();
        // 조회한 사업자 정보를 담을 응답 DTO 목록 생성
        List<BusinessResponse> responses = new ArrayList<>();

        // 조회한 각 Business Entity를 순서대로 반복
        for (Business business : businesses) {
            // Business Entity를 BusinessResponse DTO로 변환하여 목록에 추가
            responses.add(toBusinessResponse(business));
        }

        // 변환이 완료된 사업자 응답 DTO 목록 반환
        return responses;
    }

    // Business Entity를 BusinessResponse DTO로 변환
    private BusinessResponse toBusinessResponse(Business business) {
        // Business Entity의 필요한 값을 사용하여 BusinessResponse 객체 생성 후 반환
        return new BusinessResponse(
                business.getBusinessId(),
                business.getBusinessName(),
                business.getStatus(),
                business.getCreatedAt()
        );
    }
}