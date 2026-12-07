package kim.boot.ayfinal.repository;

import kim.boot.ayfinal.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;

// Order Entity의 데이터 접근을 담당하고 기본 CRUD 기능을 제공하는 Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    // orderId와 일치하는 하나의 주문을 조회하는 Query Method
    Order findByOrderId(Long orderId);
}
