package kim.boot.ayfinal.repository;

import kim.boot.ayfinal.entity.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {

    OrderItem findByOrderItemId(Long orderItemId);

    List<OrderItem> findAllByOrderIdOrderByOrderItemIdAsc(
            Long orderId
    );
}
