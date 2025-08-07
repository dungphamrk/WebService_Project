package ra.project.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ra.project.model.dto.request.invoice.CreateInvoiceRequest;
import ra.project.model.dto.request.invoice.UpdateInvoiceStatusRequest;
import ra.project.model.dto.response.APIResponse;
import ra.project.model.dto.response.DataResponse;
import ra.project.model.dto.response.Pagination;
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
    public ResponseEntity<APIResponse<InvoiceResponse>> getInvoices(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) InvoiceStatus status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {

        Pageable pageable = PageRequest.of(page, size);

        Page<InvoiceResponse> invoicePage = invoiceService
                .getInvoices(pageable, status, startDate, endDate)
                .map(this::mapToResponse);

        Pagination pagination = new Pagination(
                invoicePage.getNumber(),
                invoicePage.getSize(),
                invoicePage.getTotalPages(),
                (int) invoicePage.getTotalElements()
        );

        DataResponse<InvoiceResponse> dataResponse = new DataResponse<>(
                invoicePage.getContent(),
                pagination
        );

        APIResponse<InvoiceResponse> response = new APIResponse<>(
                true,
                "Invoices retrieved successfully",
                dataResponse,
                Collections.emptyList(),
                LocalDateTime.now()
        );

        return new ResponseEntity<>(response, HttpStatus.OK);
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
