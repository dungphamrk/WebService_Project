package ra.project.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ra.project.model.entity.Invoice;
import ra.project.model.entity.Order;
import ra.project.model.enums.InvoiceStatus;

import java.time.LocalDate;
import java.util.List;

public interface InvoiceRepository extends JpaRepository<Invoice, Integer> {
    List<Invoice> findByOrder(Order order);
    List<Invoice> findByStatus(InvoiceStatus status);
    List<Invoice> findByCreatedAtBetween(LocalDate startDate, LocalDate endDate);
}
