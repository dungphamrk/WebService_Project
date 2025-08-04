package ra.project.repository;


import org.springframework.data.jpa.repository.JpaRepository;
import ra.project.model.entity.Invoice;
import ra.project.model.entity.Payment;

import java.util.List;

public interface PaymentRepository extends JpaRepository<Payment, Integer> {
    List<Payment> findByInvoice(Invoice invoice);
}
