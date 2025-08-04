package ra.project.controller;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ra.project.model.dto.request.payment.PaymentRequest;
import ra.project.model.dto.response.APIResponse;
import ra.project.model.dto.response.DataResponse;
import ra.project.model.entity.Payment;
import ra.project.service.payment.PaymentService;

import java.time.LocalDateTime;
import java.util.Collections;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    @Autowired
    private PaymentService paymentService;

    @PostMapping
    public ResponseEntity<APIResponse<Payment>> processPayment(@RequestBody PaymentRequest request) {
        Payment payment = paymentService.processPayment(request);
        DataResponse<Payment> dataResponse = new DataResponse<>(Collections.singletonList(payment), null);
        APIResponse<Payment> apiResponse = new APIResponse<>(
                true,
                "Payment processed successfully",
                dataResponse,
                Collections.emptyList(),
                LocalDateTime.now()
        );
        return new ResponseEntity<>(apiResponse, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<APIResponse<Payment>> getPaymentById(@PathVariable Integer id) {
        Payment payment = paymentService.getPaymentById(id);
        DataResponse<Payment> dataResponse = new DataResponse<>(Collections.singletonList(payment), null);
        APIResponse<Payment> apiResponse = new APIResponse<>(
                true,
                "Payment retrieved successfully",
                dataResponse,
                Collections.emptyList(),
                LocalDateTime.now()
        );
        return new ResponseEntity<>(apiResponse, HttpStatus.OK);
    }
}