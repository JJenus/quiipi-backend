package com.quiipi.controller;

import com.quiipi.dto.*;
import com.quiipi.entity.enums.InvoiceStatus;
import com.quiipi.service.ClientService;
import com.quiipi.service.InvoiceService;
import com.quiipi.service.ProjectService;
import com.quiipi.service.SubscriptionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/clients")
@RequiredArgsConstructor
@Tag(name = "Client Management", description = "Endpoints for managing clients")
public class ClientController {
    
    private final ClientService clientService;
    private final ProjectService projectService;
    private final SubscriptionService subscriptionService;
    private final InvoiceService invoiceService;
    
    @GetMapping
    @Operation(summary = "Get all clients", description = "Returns a list of all clients with optional filters")
    public ResponseEntity<List<ClientSummaryDto>> getAllClients(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String status) {
        return ResponseEntity.ok(clientService.getAllClients(search, status));
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "Get client by ID", description = "Returns detailed information about a specific client")
    public ResponseEntity<ClientResponse> getClient(@PathVariable String id) {
        return ResponseEntity.ok(clientService.getClient(id));
    }
    
    @PostMapping
    @Operation(summary = "Create new client", description = "Creates a new client record")
    public ResponseEntity<ClientResponse> createClient(
            @Valid @RequestBody ClientCreateRequest request) {
        return new ResponseEntity<>(clientService.createClient(request), HttpStatus.CREATED);
    }
    
    @PutMapping("/{id}")
    @Operation(summary = "Update client", description = "Updates an existing client record")
    public ResponseEntity<ClientResponse> updateClient(
            @PathVariable String id,
            @Valid @RequestBody ClientUpdateRequest request) {
        return ResponseEntity.ok(clientService.updateClient(id, request));
    }
    
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete client", description = "Soft deletes a client (marks as inactive)")
    public ResponseEntity<Void> deleteClient(@PathVariable String id) {
        clientService.deleteClient(id);
        return ResponseEntity.noContent().build();
    }
    
    @GetMapping("/{id}/projects")
    @Operation(summary = "Get client projects", description = "Returns all projects for a specific client")
    public ResponseEntity<List<ProjectResponse>> getClientProjects(@PathVariable String id) {
        return ResponseEntity.ok(projectService.getProjectsByClient(id));
    }
    
    @GetMapping("/{id}/subscriptions")
    @Operation(summary = "Get client subscriptions", description = "Returns all subscriptions for a specific client")
    public ResponseEntity<List<SubscriptionResponse>> getClientSubscriptions(@PathVariable String id) {
        return ResponseEntity.ok(subscriptionService.getSubscriptionsByClient(id));
    }
    
    @GetMapping("/{id}/financial-summary")
    @Operation(summary = "Get client financial summary", description = "Returns financial summary for a specific client")
    public ResponseEntity<ClientFinancialSummary> getClientFinancialSummary(@PathVariable String id) {
        return ResponseEntity.ok(clientService.getClientFinancialSummary(id));
    }
    
    /**
     * Get all invoices for a specific client
     */
    @GetMapping("/{clientId}/invoices")
    @Operation(summary = "Get client invoices", description = "Returns all invoices for a specific client with optional status filter")
    public ResponseEntity<List<InvoiceResponse>> getClientInvoices(
            @PathVariable String clientId,
            @RequestParam(required = false) InvoiceStatus status) {
        return ResponseEntity.ok(invoiceService.getAllInvoices(
            status != null ? status.name() : null, 
            clientId
        ));
    }
    
    /**
     * Get invoice summary for a specific client
     */
    @GetMapping("/{clientId}/invoices/summary")
    @Operation(summary = "Get client invoice summary", description = "Returns invoice summary statistics for a specific client")
    public ResponseEntity<ClientInvoiceSummary> getClientInvoiceSummary(@PathVariable String clientId) {
        return ResponseEntity.ok(invoiceService.getClientInvoiceSummary(clientId));
    }
}