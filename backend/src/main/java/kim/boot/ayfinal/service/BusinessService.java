package kim.boot.ayfinal.service;

import kim.boot.ayfinal.dto.BusinessResponse;
import kim.boot.ayfinal.entity.Business;
import kim.boot.ayfinal.repository.BusinessRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BusinessService {

    private final BusinessRepository businessRepository;

    @Transactional(readOnly = true)
    public List<BusinessResponse> getBusinesses() {
        List<Business> businesses =
                businessRepository.findAllByOrderByBusinessIdAsc();
        List<BusinessResponse> responses = new ArrayList<>();

        for (Business business : businesses) {
            responses.add(toBusinessResponse(business));
        }

        return responses;
    }

    private BusinessResponse toBusinessResponse(Business business) {
        return new BusinessResponse(
                business.getBusinessId(),
                business.getBusinessName(),
                business.getStatus(),
                business.getCreatedAt()
        );
    }
}
