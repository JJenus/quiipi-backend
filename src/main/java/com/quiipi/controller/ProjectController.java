package com.quiipi.controller;

import com.quiipi.dto.*;
import com.quiipi.entity.enums.MilestoneStatus;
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
import java.util.Map;

@RestController
@RequestMapping("/projects")
@RequiredArgsConstructor
@Tag(name = "Project Management", description = "Endpoints for managing projects")
public class ProjectController {
    
    private final ProjectService projectService;
    private final SubscriptionService subscriptionService;
    private final InvoiceService invoiceService;
    
    // ============== Basic CRUD Operations ==============
    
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
    
    @PatchMapping("/{id}")
    @Operation(summary = "Partially update project", description = "Updates specific fields of a project")
    public ResponseEntity<ProjectResponse> patchProject(
            @PathVariable String id,
            @RequestBody Map<String, Object> updates) {
        return ResponseEntity.ok(projectService.patchProject(id, updates));
    }
    
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete project", description = "Deletes a project")
    public ResponseEntity<Void> deleteProject(@PathVariable String id) {
        projectService.deleteProject(id);
        return ResponseEntity.noContent().build();
    }
    
    // ============== Milestone Management ==============
    
    @GetMapping("/{projectId}/milestones")
    @Operation(summary = "Get project milestones", description = "Returns all milestones for a project")
    public ResponseEntity<List<MilestoneSummaryDto>> getProjectMilestones(@PathVariable String projectId) {
        return ResponseEntity.ok(projectService.getProjectMilestones(projectId));
    }
    
    @GetMapping("/{projectId}/milestones/{milestoneId}")
    @Operation(summary = "Get milestone by ID", description = "Returns a specific milestone")
    public ResponseEntity<MilestoneSummaryDto> getMilestone(
            @PathVariable String projectId,
            @PathVariable String milestoneId) {
        return ResponseEntity.ok(projectService.getMilestone(projectId, milestoneId));
    }
    
    @PostMapping("/{projectId}/milestones")
    @Operation(summary = "Add milestone", description = "Adds a new milestone to a project")
    public ResponseEntity<MilestoneSummaryDto> addMilestone(
            @PathVariable String projectId,
            @Valid @RequestBody MilestoneCreateRequest request) {
        return new ResponseEntity<>(projectService.addMilestone(projectId, request), HttpStatus.CREATED);
    }
    
    @PutMapping("/{projectId}/milestones/{milestoneId}")
    @Operation(summary = "Update milestone", description = "Updates an existing milestone")
    public ResponseEntity<MilestoneSummaryDto> updateMilestone(
            @PathVariable String projectId,
            @PathVariable String milestoneId,
            @Valid @RequestBody MilestoneUpdateRequest request) {
        return ResponseEntity.ok(projectService.updateMilestone(projectId, milestoneId, request));
    }
    
    @PatchMapping("/{projectId}/milestones/{milestoneId}")
    @Operation(summary = "Partially update milestone", description = "Updates specific fields of a milestone")
    public ResponseEntity<MilestoneSummaryDto> patchMilestone(
            @PathVariable String projectId,
            @PathVariable String milestoneId,
            @RequestBody Map<String, Object> updates) {
        return ResponseEntity.ok(projectService.patchMilestone(projectId, milestoneId, updates));
    }
    
    @DeleteMapping("/{projectId}/milestones/{milestoneId}")
    @Operation(summary = "Delete milestone", description = "Deletes a milestone")
    public ResponseEntity<Void> deleteMilestone(
            @PathVariable String projectId,
            @PathVariable String milestoneId) {
        projectService.deleteMilestone(projectId, milestoneId);
        return ResponseEntity.noContent().build();
    }
    
    @PostMapping("/{projectId}/milestones/{milestoneId}/generate-invoice")
    @Operation(summary = "Generate invoice from milestone", description = "Generates an invoice from a completed milestone")
    public ResponseEntity<InvoiceResponse> generateInvoiceFromMilestone(
            @PathVariable String projectId,
            @PathVariable String milestoneId) {
        return ResponseEntity.ok(projectService.generateInvoiceFromMilestone(projectId, milestoneId));
    }
    
    // ============== Project Queries ==============
    
    @GetMapping("/search")
    @Operation(summary = "Search projects", description = "Searches projects by name or description")
    public ResponseEntity<List<ProjectResponse>> searchProjects(
            @RequestParam String query) {
        return ResponseEntity.ok(projectService.searchProjects(query));
    }
    
    @GetMapping("/upcoming-deadlines")
    @Operation(summary = "Get upcoming deadlines", description = "Returns projects with deadlines in the next 7 days")
    public ResponseEntity<List<ProjectResponse>> getUpcomingDeadlines() {
        return ResponseEntity.ok(projectService.getUpcomingDeadlines());
    }
    
    @GetMapping("/overdue")
    @Operation(summary = "Get overdue projects", description = "Returns projects that are past their deadline")
    public ResponseEntity<List<ProjectResponse>> getOverdueProjects() {
        return ResponseEntity.ok(projectService.getOverdueProjects());
    }
    
    @GetMapping("/statistics")
    @Operation(summary = "Get project statistics", description = "Returns summary statistics for all projects")
    public ResponseEntity<ProjectStatisticsDto> getProjectStatistics() {
        return ResponseEntity.ok(projectService.getProjectStatistics());
    }
    
    @GetMapping("/{id}/statistics")
    @Operation(summary = "Get project detailed statistics", description = "Returns detailed statistics for a specific project")
    public ResponseEntity<ProjectDetailedStatisticsDto> getProjectDetailedStatistics(@PathVariable String id) {
        return ResponseEntity.ok(projectService.getProjectDetailedStatistics(id));
    }
    
    @GetMapping("/{id}/timeline")
    @Operation(summary = "Get project timeline", description = "Returns project timeline with milestones and deadlines")
    public ResponseEntity<ProjectTimelineDto> getProjectTimeline(@PathVariable String id) {
        return ResponseEntity.ok(projectService.getProjectTimeline(id));
    }
    
    @GetMapping("/{id}/progress")
    @Operation(summary = "Get project progress", description = "Returns project progress percentage based on milestones")
    public ResponseEntity<ProjectProgressDto> getProjectProgress(@PathVariable String id) {
        return ResponseEntity.ok(projectService.getProjectProgress(id));
    }
    
    // ============== Related Resources ==============
    
    @GetMapping("/{id}/subscriptions")
    @Operation(summary = "Get project subscriptions", description = "Returns all subscriptions for a specific project")
    public ResponseEntity<List<SubscriptionResponse>> getProjectSubscriptions(@PathVariable String id) {
        return ResponseEntity.ok(subscriptionService.getSubscriptionsByProject(id));
    }
    
    @GetMapping("/{id}/invoices")
    @Operation(summary = "Get project invoices", description = "Returns all invoices for a specific project")
    public ResponseEntity<List<InvoiceResponse>> getProjectInvoices(@PathVariable String id) {
        return ResponseEntity.ok(invoiceService.getInvoicesByProject(id));
    }
    
    @GetMapping("/{id}/invoice-summary")
    @Operation(summary = "Get project invoice summary", description = "Returns invoice summary statistics for a project")
    public ResponseEntity<ProjectInvoiceSummary> getProjectInvoiceSummary(@PathVariable String id) {
        return ResponseEntity.ok(invoiceService.getProjectInvoiceSummary(id));
    }
}