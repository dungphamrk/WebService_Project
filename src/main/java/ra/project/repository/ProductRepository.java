package ra.project.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ra.project.model.entity.Product;

@Repository
public interface ProductRepository extends JpaRepository<Product,Integer> {
    Product findByProductId(Integer productId);
}
