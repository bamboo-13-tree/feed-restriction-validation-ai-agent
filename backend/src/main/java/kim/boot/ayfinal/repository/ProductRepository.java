package kim.boot.ayfinal.repository;

import kim.boot.ayfinal.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

// Product Entity의 데이터 접근을 담당하고 기본 CRUD 기능을 제공하는 Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    // productId와 일치하는 하나의 상품을 조회하는 Query Method
    Product findByProductId(Long productId);

    // businessId와 일치하는 전체 상품을 productId 기준 오름차순으로 조회하는 Query Method
    List<Product> findAllByBusinessIdOrderByProductIdAsc(
            Long businessId
    );
}
