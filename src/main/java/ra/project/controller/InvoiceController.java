package ra.project.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ra.project.model.dto.request.invoice.CreateInvoiceRequest;
import ra.project.model.dto.request.invoice.UpdateInvoiceStatusRequest;
import ra.project.model.dto.response.APIResponse;
import ra.project.model.dto.response.DataResponse;
import ra.project.model.dto.response.invoice.InvoiceResponse;
import ra.project.model.entity.Invoice;
import ra.project.model.enums.InvoiceStatus;
import ra.project.service.invoice.InvoiceService;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;

@RestController
@RequestMapping("/api/invoices")
public class InvoiceController {

    @Autowired
    private InvoiceService invoiceService;

    @GetMapping
    public ResponseEntity<APIResponse<Page<InvoiceResponse>>> getInvoices(
            Pageable pageable,
            @RequestParam(required = false) InvoiceStatus status,
            @RequestParam(required = false) LocalDate startDate,
            @RequestParam(required = false) LocalDate endDate) {

        Page<InvoiceResponse> responsePage = invoiceService
                .getInvoices(pageable, status, startDate, endDate)
                .map(this::mapToResponse);

        return buildResponse(responsePage, "Invoices retrieved successfully", HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<APIResponse<InvoiceResponse>> getInvoiceById(@PathVariable Integer id) {
        Invoice invoice = invoiceService.getInvoiceById(id);
        return buildResponse(mapToResponse(invoice), "Invoice retrieved successfully", HttpStatus.OK);
    }

    @PostMapping
    public ResponseEntity<APIResponse<InvoiceResponse>> createInvoice(@RequestBody CreateInvoiceRequest request) {
        Invoice invoice = invoiceService.createInvoiceFromOrder(request.getOrderId());
        return buildResponse(mapToResponse(invoice), "Invoice created successfully", HttpStatus.CREATED);
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<APIResponse<InvoiceResponse>> updateInvoiceStatus(
            @PathVariable Integer id,
            @RequestBody UpdateInvoiceStatusRequest request) {
        Invoice invoice = invoiceService.updateInvoiceStatus(id, InvoiceStatus.valueOf(request.getStatus().toUpperCase()));
        return buildResponse(mapToResponse(invoice), "Invoice status updated successfully", HttpStatus.OK);
    }

    @GetMapping("/order/{orderId}")
    public ResponseEntity<APIResponse<InvoiceResponse>> getInvoiceByOrderId(@PathVariable Integer orderId) {
        Invoice invoice = invoiceService.getInvoiceByOrderId(orderId);
        return buildResponse(mapToResponse(invoice), "Invoice retrieved successfully", HttpStatus.OK);
    }

    private InvoiceResponse mapToResponse(Invoice invoice) {
        return InvoiceResponse.builder()
                .id(invoice.getId())
                .orderId(invoice.getOrder().getId())
                .status(invoice.getStatus())
                .totalAmount(invoice.getTotalAmount())
                .createdAt(invoice.getCreatedAt())
                .updatedAt(invoice.getUpdatedAt())
                .build();
    }

    private <T> ResponseEntity<APIResponse<T>> buildResponse(T data, String message, HttpStatus status) {
        DataResponse<T> dataResponse = new DataResponse<>(Collections.singletonList(data), null);
        APIResponse<T> apiResponse = new APIResponse<>(
                true,
                message,
                dataResponse,
                Collections.emptyList(),
                LocalDateTime.now()
        );
        return new ResponseEntity<>(apiResponse, status);
    }
}
