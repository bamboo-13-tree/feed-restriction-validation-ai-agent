package kim.boot.ayfinal.repository;

import kim.boot.ayfinal.entity.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

// OrderItem Entity의 데이터 접근을 담당하고 기본 CRUD 기능을 제공하는 Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {

    // orderItemId와 일치하는 하나의 주문 품목을 조회하는 Query Method
    OrderItem findByOrderItemId(Long orderItemId);

    // orderId와 일치하는 전체 주문 품목을 orderItemId 기준 오름차순으로 조회하는 Query Method
    List<OrderItem> findAllByOrderIdOrderByOrderItemIdAsc(
            Long orderId
    );
}
