package ra.project.repository;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import ra.project.model.entity.Order;
import ra.project.model.entity.OrderItem;

import java.util.List;

public interface OrderItemRepository extends JpaRepository<OrderItem, Integer> {
    List<OrderItem> findByOrder(Order order);
    @Query("SELECT oi.product, SUM(oi.quantity) as totalSold " +
            "FROM OrderItem oi WHERE oi.order.status = 'CONFIRMED' OR oi.order.status = 'SHIPPED' " +
            "GROUP BY oi.product ORDER BY totalSold DESC")
    List<Object[]> topSellingProducts(Pageable pageable);
}