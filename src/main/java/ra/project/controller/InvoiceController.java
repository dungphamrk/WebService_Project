package ra.project.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ra.project.model.dto.response.APIResponse;
import ra.project.model.dto.response.DataResponse;
import ra.project.model.entity.Invoice;
import ra.project.model.enums.InvoiceStatus;
import ra.project.service.invoice.InvoiceService;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;

@RestController
@RequestMapping("/api")
public class InvoiceController {

    @Autowired
    private InvoiceService invoiceService;

    @GetMapping("/invoices")
    public ResponseEntity<APIResponse<Page<Invoice>>> getInvoices(
            Pageable pageable,
            @RequestParam(required = false) InvoiceStatus status,
            @RequestParam(required = false) LocalDate startDate,
            @RequestParam(required = false) LocalDate endDate) {
        Page<Invoice> invoices = invoiceService.getInvoices(pageable, status, startDate, endDate);
        DataResponse<Page<Invoice>> dataResponse = new DataResponse<>(Collections.singletonList(invoices), null);
        APIResponse<Page<Invoice>> apiResponse = new APIResponse<>(
                true,
                "Invoices retrieved successfully",
                dataResponse,
                Collections.emptyList(),
                LocalDateTime.now()
        );
        return new ResponseEntity<>(apiResponse, HttpStatus.OK);
    }

    @GetMapping("/invoices/{id}")
    public ResponseEntity<APIResponse<Invoice>> getInvoiceById(@PathVariable Integer id) {
        Invoice invoice = invoiceService.getInvoiceById(id);
        DataResponse<Invoice> dataResponse = new DataResponse<>(Collections.singletonList(invoice), null);
        APIResponse<Invoice> apiResponse = new APIResponse<>(
                true,
                "Invoice retrieved successfully",
                dataResponse,
                Collections.emptyList(),
                LocalDateTime.now()
        );
        return new ResponseEntity<>(apiResponse, HttpStatus.OK);
    }

    @PostMapping("/invoices")
    public ResponseEntity<APIResponse<Invoice>> createInvoice(@RequestBody Integer orderId) {
        Invoice invoice = invoiceService.createInvoiceFromOrder(
                invoiceService.getInvoiceByOrderId(orderId).getOrder());
        DataResponse<Invoice> dataResponse = new DataResponse<>(Collections.singletonList(invoice), null);
        APIResponse<Invoice> apiResponse = new APIResponse<>(
                true,
                "Invoice created successfully",
                dataResponse,
                Collections.emptyList(),
                LocalDateTime.now()
        );
        return new ResponseEntity<>(apiResponse, HttpStatus.CREATED);
    }

    @PutMapping("/invoices/{id}/status")
    public ResponseEntity<APIResponse<Invoice>> updateInvoiceStatus(
            @PathVariable Integer id,
            @RequestBody String status) {
        Invoice invoice = invoiceService.updateInvoiceStatus(id, InvoiceStatus.valueOf(status.toUpperCase()));
        DataResponse<Invoice> dataResponse = new DataResponse<>(Collections.singletonList(invoice), null);
        APIResponse<Invoice> apiResponse = new APIResponse<>(
                true,
                "Invoice status updated successfully",
                dataResponse,
                Collections.emptyList(),
                LocalDateTime.now()
        );
        return new ResponseEntity<>(apiResponse, HttpStatus.OK);
    }

    @GetMapping("/orders/{orderId}/invoice")
    public ResponseEntity<APIResponse<Invoice>> getInvoiceByOrderId(@PathVariable Integer orderId) {
        Invoice invoice = invoiceService.getInvoiceByOrderId(orderId);
        DataResponse<Invoice> dataResponse = new DataResponse<>(Collections.singletonList(invoice), null);
        APIResponse<Invoice> apiResponse = new APIResponse<>(
                true,
                "Invoice retrieved successfully",
                dataResponse,
                Collections.emptyList(),
                LocalDateTime.now()
        );
        return new ResponseEntity<>(apiResponse, HttpStatus.OK);
    }
}