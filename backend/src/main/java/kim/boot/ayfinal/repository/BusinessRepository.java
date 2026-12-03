package kim.boot.ayfinal.repository;

import kim.boot.ayfinal.entity.Business;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

// Business Entity의 데이터 접근을 담당하고 기본 CRUD 기능을 제공하는 Repository
public interface BusinessRepository extends JpaRepository<Business, Long> {

    // 전체 사업자를 businessId 기준 오름차순으로 조회하는 Query Method
    List<Business> findAllByOrderByBusinessIdAsc();
}
