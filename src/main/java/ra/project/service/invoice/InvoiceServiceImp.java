package ra.project.service.invoice;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ra.project.model.entity.Invoice;
import ra.project.model.entity.Order;
import ra.project.model.enums.InvoiceStatus;
import ra.project.repository.InvoiceRepository;
import ra.project.repository.OrderRepository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class InvoiceServiceImp implements InvoiceService {

    @Autowired
    private InvoiceRepository invoiceRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Override
    public Page<Invoice> getInvoices(Pageable pageable, InvoiceStatus status, LocalDate startDate, LocalDate endDate) {
        List<Invoice> invoices = new ArrayList<>();
        if (status != null && startDate != null && endDate != null) {
            invoices = invoiceRepository.findByStatus(status);
            invoices.retainAll(invoiceRepository.findByCreatedAtBetween(startDate, endDate));
        } else if (status != null) {
            invoices = invoiceRepository.findByStatus(status);
        } else if (startDate != null && endDate != null) {
            invoices = invoiceRepository.findByCreatedAtBetween(startDate, endDate);
        } else {
            invoices = invoiceRepository.findAll();
        }
        return invoiceRepository.findAll(pageable);
    }

    @Override
    public Invoice getInvoiceById(Integer id) {
        return invoiceRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Invoice not found: " + id));
    }



    @Override
    @Transactional
    public Invoice createInvoiceFromOrder(Integer orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new EntityNotFoundException("Order not found with ID: " + orderId));

        Invoice invoice = Invoice.builder()
                .order(order)
                .status(InvoiceStatus.UNPAID)
                .totalAmount(order.getTotalPrice())
                .createdAt(LocalDate.now())
                .updatedAt(LocalDate.now())
                .build();

        return invoiceRepository.save(invoice);
    }

    @Override
    @Transactional
    public Invoice updateInvoiceStatus(Integer id, InvoiceStatus status) {
        Invoice invoice = invoiceRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Invoice not found: " + id));
        invoice.setStatus(status);
        invoice.setUpdatedAt(LocalDate.now());
        return invoiceRepository.save(invoice);
    }

    @Override
    public Invoice getInvoiceByOrderId(Integer orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new EntityNotFoundException("Order not found: " + orderId));
        List<Invoice> invoices = invoiceRepository.findByOrder(order);
        if (invoices.isEmpty()) {
            throw new EntityNotFoundException("No invoice found for order: " + orderId);
        }
        return invoices.get(0);
    }
}
