package kim.boot.ayfinal.repository;

import kim.boot.ayfinal.entity.Shipment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ShipmentRepository extends JpaRepository<Shipment, Long> {

    Shipment findByShipmentId(Long shipmentId);

    List<Shipment> findAllByBusinessIdOrderByCreatedAtDescShipmentIdDesc(
            Long businessId
    );
}
