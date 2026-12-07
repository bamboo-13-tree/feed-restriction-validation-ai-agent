package kim.boot.ayfinal.repository;

import kim.boot.ayfinal.entity.Shipment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

// Shipment Entity의 데이터 접근을 담당하고 기본 CRUD 기능을 제공하는 Repository
public interface ShipmentRepository extends JpaRepository<Shipment, Long> {

    // shipmentId와 일치하는 하나의 출고를 조회하는 Query Method
    Shipment findByShipmentId(Long shipmentId);

    // businessId와 일치하는 전체 출고를 생성 일시와 shipmentId 기준 내림차순으로 조회하는 Query Method
    List<Shipment> findAllByBusinessIdOrderByCreatedAtDescShipmentIdDesc(
            Long businessId
    );
}
