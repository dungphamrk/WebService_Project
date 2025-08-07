package ra.project.controller;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ra.project.mapper.PaymentMapper;
import ra.project.model.dto.request.payment.PaymentRequest;
import ra.project.model.dto.response.APIResponse;
import ra.project.model.dto.response.DataResponse;
import ra.project.model.dto.response.payment.PaymentResponse;
import ra.project.model.entity.Payment;
import ra.project.service.payment.PaymentService;

import java.time.LocalDateTime;
import java.util.Collections;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    @Autowired
    private PaymentService paymentService;

    // Process Payment
    @PostMapping
    public ResponseEntity<APIResponse<PaymentResponse>> processPayment(
            @Valid @RequestBody PaymentRequest request) {

        Payment payment = paymentService.processPayment(request);
        PaymentResponse paymentResponse = PaymentMapper.toResponse(payment);

        DataResponse<PaymentResponse> dataResponse = new DataResponse<>(
                Collections.singletonList(paymentResponse),
                null
        );

        APIResponse<PaymentResponse> apiResponse = new APIResponse<>(
                true,
                "Payment processed successfully",
                dataResponse,
                Collections.emptyList(),
                LocalDateTime.now()
        );

        return new ResponseEntity<>(apiResponse, HttpStatus.CREATED);
    }

    // Get Payment by ID
    @GetMapping("/{id}")
    public ResponseEntity<APIResponse<PaymentResponse>> getPaymentById(@PathVariable Integer id) {
        Payment payment = paymentService.getPaymentById(id);
        PaymentResponse paymentResponse = PaymentMapper.toResponse(payment);

        DataResponse<PaymentResponse> dataResponse = new DataResponse<>(
                Collections.singletonList(paymentResponse),
                null
        );

        APIResponse<PaymentResponse> apiResponse = new APIResponse<>(
                true,
                "Payment retrieved successfully",
                dataResponse,
                Collections.emptyList(),
                LocalDateTime.now()
        );

        return new ResponseEntity<>(apiResponse, HttpStatus.OK);
    }
}
