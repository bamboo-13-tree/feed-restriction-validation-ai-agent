package kim.boot.ayfinal.repository;

import kim.boot.ayfinal.entity.ShipmentItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ShipmentItemRepository extends JpaRepository<ShipmentItem, Long> {

    List<ShipmentItem> findAllByShipmentIdOrderByShipmentItemIdAsc(
            Long shipmentId
    );
}
