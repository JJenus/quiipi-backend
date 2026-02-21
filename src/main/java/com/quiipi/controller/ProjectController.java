package com.quiipi.controller;

import com.quiipi.dto.*;
import com.quiipi.entity.enums.ProjectStatus;
import com.quiipi.service.ProjectService;
import com.quiipi.service.InvoiceService;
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
@RequestMapping("/projects")
@RequiredArgsConstructor
@Tag(name = "Project Management", description = "Endpoints for managing projects")
public class ProjectController {
    
    private final ProjectService projectService;
    private final SubscriptionService subscriptionService;
    private final InvoiceService invoiceService;
    
    @GetMapping
    @Operation(summary = "Get all projects", description = "Returns a list of all projects with optional filters")
    public ResponseEntity<List<ProjectResponse>> getAllProjects(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String clientId) {
        return ResponseEntity.ok(projectService.getAllProjects(status, clientId));
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "Get project by ID", description = "Returns detailed information about a specific project")
    public ResponseEntity<ProjectResponse> getProject(@PathVariable String id) {
        return ResponseEntity.ok(projectService.getProject(id));
    }
    
    @PostMapping
    @Operation(summary = "Create new project", description = "Creates a new project")
    public ResponseEntity<ProjectResponse> createProject(
            @Valid @RequestBody ProjectCreateRequest request) {
        return new ResponseEntity<>(projectService.createProject(request), HttpStatus.CREATED);
    }
    
    @PutMapping("/{id}")
    @Operation(summary = "Update project", description = "Updates an existing project")
    public ResponseEntity<ProjectResponse> updateProject(
            @PathVariable String id,
            @Valid @RequestBody ProjectCreateRequest request) {
        return ResponseEntity.ok(projectService.updateProject(id, request));
    }
    
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete project", description = "Deletes a project")
    public ResponseEntity<Void> deleteProject(@PathVariable String id) {
        projectService.deleteProject(id);
        return ResponseEntity.noContent().build();
    }
    
    @PatchMapping("/{id}/status")
    @Operation(summary = "Update project status", description = "Updates the status of a project")
    public ResponseEntity<ProjectResponse> updateProjectStatus(
            @PathVariable String id,
            @RequestParam ProjectStatus status) {
        return ResponseEntity.ok(projectService.updateProjectStatus(id, status));
    }
    
    @GetMapping("/{id}/subscriptions")
    @Operation(summary = "Get project subscriptions", description = "Returns all subscriptions for a specific project")
    public ResponseEntity<List<SubscriptionResponse>> getProjectSubscriptions(@PathVariable String id) {
        return ResponseEntity.ok(subscriptionService.getSubscriptionsByProject(id));
    }
    
    @GetMapping("/upcoming-deadlines")
    @Operation(summary = "Get upcoming deadlines", description = "Returns projects with approaching deadlines")
    public ResponseEntity<List<ProjectResponse>> getUpcomingDeadlines() {
        return ResponseEntity.ok(projectService.getUpcomingDeadlines());
    }
    
    @GetMapping("/{id}/invoices")
@Operation(summary = "Get project invoices", description = "Returns all invoices for a specific project")
public ResponseEntity<List<InvoiceResponse>> getProjectInvoices(@PathVariable String id) {
    return ResponseEntity.ok(invoiceService.getInvoicesByProject(id));
}

// @GetMapping("/{id}/invoices/status/{status}")
// @Operation(summary = "Get project invoices by status", description = "Returns invoices for a project filtered by status")
// public ResponseEntity<List<InvoiceResponse>> getProjectInvoicesByStatus(
//         @PathVariable String id,
//         @PathVariable InvoiceStatus status) {
//     return ResponseEntity.ok(invoiceService.getInvoicesByProjectAndStatus(id, status));
// }

@GetMapping("/{id}/invoice-summary")
@Operation(summary = "Get project invoice summary", description = "Returns invoice summary statistics for a project")
public ResponseEntity<ProjectInvoiceSummary> getProjectInvoiceSummary(@PathVariable String id) {
    return ResponseEntity.ok(invoiceService.getProjectInvoiceSummary(id));
}
} 