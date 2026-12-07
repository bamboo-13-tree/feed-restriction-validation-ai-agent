package kim.boot.ayfinal.repository;

import kim.boot.ayfinal.entity.ShipmentItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

// ShipmentItem Entity의 데이터 접근을 담당하고 기본 CRUD 기능을 제공하는 Repository
public interface ShipmentItemRepository extends JpaRepository<ShipmentItem, Long> {

    // shipmentId와 일치하는 전체 출고 품목을 shipmentItemId 기준 오름차순으로 조회하는 Query Method
    List<ShipmentItem> findAllByShipmentIdOrderByShipmentItemIdAsc(
            Long shipmentId
    );
}
