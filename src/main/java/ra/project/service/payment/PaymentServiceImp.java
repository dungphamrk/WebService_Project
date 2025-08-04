package ra.project.service.payment;


import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ra.project.model.dto.request.payment.PaymentRequest;
import ra.project.model.entity.Invoice;
import ra.project.model.entity.Order;
import ra.project.model.entity.Payment;
import ra.project.model.enums.InvoiceStatus;
import ra.project.model.enums.OrderStatus;
import ra.project.model.enums.PaymentStatus;
import ra.project.repository.InvoiceRepository;
import ra.project.repository.OrderRepository;
import ra.project.repository.PaymentRepository;

import java.time.LocalDate;
import java.util.UUID;

@Service
public class PaymentServiceImp implements PaymentService {

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private InvoiceRepository invoiceRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Override
    @Transactional
    public Payment processPayment(PaymentRequest request) {
        Invoice invoice = invoiceRepository.findById(request.getInvoiceId())
                .orElseThrow(() -> new EntityNotFoundException("Invoice not found: " + request.getInvoiceId()));
        if (invoice.getStatus() != InvoiceStatus.UNPAID) {
            throw new IllegalStateException("Invoice is not in UNPAID status");
        }

        PaymentStatus paymentStatus = simulatePaymentProcessing(); // Giả lập xử lý thanh toán
        Payment payment = Payment.builder()
                .invoice(invoice)
                .method(request.getMethod())
                .amount(request.getAmount())
                .status(paymentStatus)
                .transactionId(UUID.randomUUID().toString())
                .createdAt(LocalDate.now())
                .build();

        if (paymentStatus == PaymentStatus.SUCCESS) {
            invoice.setStatus(InvoiceStatus.PAID);
            invoice.setUpdatedAt(LocalDate.now());
            invoiceRepository.save(invoice);

            Order order = invoice.getOrder();
            order.setStatus(OrderStatus.CONFIRMED);
            order.setUpdatedAt(LocalDate.now());
            orderRepository.save(order);
        } else {
            invoice.setStatus(InvoiceStatus.FAILED);
            invoice.setUpdatedAt(LocalDate.now());
            invoiceRepository.save(invoice);
        }

        return paymentRepository.save(payment);
    }

    @Override
    public Payment getPaymentById(Integer id) {
        return paymentRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Payment not found: " + id));
    }

    private PaymentStatus simulatePaymentProcessing() {
        // Giả lập xử lý thanh toán (thay thế bằng logic thực tế nếu có)
        return Math.random() > 0.1 ? PaymentStatus.SUCCESS : PaymentStatus.FAILED;
    }
}