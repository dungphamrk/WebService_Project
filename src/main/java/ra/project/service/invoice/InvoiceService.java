package ra.project.service.invoice;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import ra.project.model.entity.Invoice;
import ra.project.model.entity.Order;
import ra.project.model.enums.InvoiceStatus;

import java.time.LocalDate;

public interface InvoiceService {
    Page<Invoice> getInvoices(Pageable pageable, InvoiceStatus status, LocalDate startDate, LocalDate endDate);
    Invoice getInvoiceById(Integer id);
    Invoice createInvoiceFromOrder(Integer orderId);
    Invoice updateInvoiceStatus(Integer id, InvoiceStatus status);
    Invoice getInvoiceByOrderId(Integer orderId);
}