package com.quiipi.controller;

import com.quiipi.dto.*;
import com.quiipi.service.InvoiceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/invoices")
@RequiredArgsConstructor
@Tag(name = "Invoice Management", description = "Endpoints for managing invoices")
public class InvoiceController {
    
    private final InvoiceService invoiceService;
    
    @GetMapping
    @Operation(summary = "Get all invoices", description = "Returns a list of all invoices with optional filters")
    public ResponseEntity<List<InvoiceResponse>> getAllInvoices(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String clientId) {
        return ResponseEntity.ok(invoiceService.getAllInvoices(status, clientId));
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "Get invoice by ID", description = "Returns detailed information about a specific invoice")
    public ResponseEntity<InvoiceResponse> getInvoice(@PathVariable String id) {
        return ResponseEntity.ok(invoiceService.getInvoice(id));
    }
    
    @PostMapping
    @Operation(summary = "Create new invoice", description = "Creates a new invoice")
    public ResponseEntity<InvoiceResponse> createInvoice(
            @Valid @RequestBody InvoiceCreateRequest request) {
        return new ResponseEntity<>(invoiceService.createInvoice(request), HttpStatus.CREATED);
    }
    
    @PutMapping("/{id}")
    @Operation(summary = "Update invoice", description = "Updates an existing invoice")
    public ResponseEntity<InvoiceResponse> updateInvoice(
            @PathVariable String id,
            @Valid @RequestBody InvoiceCreateRequest request) {
        return ResponseEntity.ok(invoiceService.updateInvoice(id, request));
    }
    
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete invoice", description = "Deletes an invoice")
    public ResponseEntity<Void> deleteInvoice(@PathVariable String id) {
        invoiceService.deleteInvoice(id);
        return ResponseEntity.noContent().build();
    }
    
    @PostMapping("/{id}/send")
    @Operation(summary = "Send invoice", description = "Sends an invoice via email")
    public ResponseEntity<Void> sendInvoice(@PathVariable String id) {
        invoiceService.sendInvoice(id);
        return ResponseEntity.ok().build();
    }
    
    @PostMapping("/{id}/payments")
    @Operation(summary = "Add payment", description = "Adds a payment to an invoice")
    public ResponseEntity<InvoiceResponse> addPayment(
            @PathVariable String id,
            @Valid @RequestBody InvoicePaymentRequest request) {
        return ResponseEntity.ok(invoiceService.addPayment(id, request));
    }
    
    @GetMapping("/overdue")
    @Operation(summary = "Get overdue invoices", description = "Returns all overdue invoices")
    public ResponseEntity<List<InvoiceResponse>> getOverdueInvoices() {
        return ResponseEntity.ok(invoiceService.getOverdueInvoices());
    }
    
    @GetMapping("/pending")
    @Operation(summary = "Get pending invoices", description = "Returns all pending invoices (sent, partially paid, overdue)")
    public ResponseEntity<List<InvoiceResponse>> getPendingInvoices() {
        return ResponseEntity.ok(invoiceService.getPendingInvoices());
    }
    
    @PostMapping("/generate-number")
    @Operation(summary = "Generate invoice number", description = "Generates the next invoice number")
    public ResponseEntity<InvoiceNumberResponse> generateInvoiceNumber() {
        String number = invoiceService.generateInvoiceNumber();
        return ResponseEntity.ok(new InvoiceNumberResponse(number));
    }
}