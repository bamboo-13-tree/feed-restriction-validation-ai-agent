package kim.boot.ayfinal.repository;

import kim.boot.ayfinal.entity.Lot;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

// Lot Entity의 데이터 접근을 담당하고 기본 CRUD 기능을 제공하는 Repository
public interface LotRepository extends JpaRepository<Lot, Long> {

    // lotId와 일치하는 하나의 Lot을 조회하는 Query Method
    Lot findByLotId(Long lotId);

    // businessId와 일치하는 전체 Lot을 lotId 기준 오름차순으로 조회하는 Query Method
    List<Lot> findAllByBusinessIdOrderByLotIdAsc(
            Long businessId
    );
}
