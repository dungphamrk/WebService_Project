package ra.project.service.payment;

import ra.project.model.dto.request.payment.PaymentRequest;
import ra.project.model.entity.Payment;

public interface PaymentService {
    Payment processPayment(PaymentRequest request);
    Payment getPaymentById(Integer id);
}
