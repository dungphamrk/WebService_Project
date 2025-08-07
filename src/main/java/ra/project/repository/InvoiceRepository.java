package ra.project.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ra.project.model.entity.Invoice;
import ra.project.model.entity.Order;
import ra.project.model.enums.InvoiceStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface InvoiceRepository extends JpaRepository<Invoice, Integer> {
    List<Invoice> findByOrder(Order order);
    List<Invoice> findByStatus(InvoiceStatus status);
    List<Invoice> findByCreatedAtBetween(LocalDate startDate, LocalDate endDate);
    @Query("SELECT SUM(i.totalAmount) FROM Invoice i WHERE i.status = 'PAID' AND i.createdAt BETWEEN :startDate AND :endDate")
    BigDecimal sumRevenueInPeriod(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    @Query("SELECT FUNCTION('MONTH', i.createdAt) as month, SUM(i.totalAmount) as total " +
            "FROM Invoice i WHERE i.status = 'PAID' AND i.createdAt BETWEEN :startDate AND :endDate " +
            "GROUP BY FUNCTION('MONTH', i.createdAt)")
    List<Object[]> revenueByMonth(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);
}
