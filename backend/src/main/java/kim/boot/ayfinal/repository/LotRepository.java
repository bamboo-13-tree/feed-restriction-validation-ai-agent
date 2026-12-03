package kim.boot.ayfinal.repository;

import kim.boot.ayfinal.entity.Lot;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LotRepository extends JpaRepository<Lot, Long> {

    Lot findByLotId(Long lotId);

    List<Lot> findAllByBusinessIdOrderByLotIdAsc(
            Long businessId
    );
}
