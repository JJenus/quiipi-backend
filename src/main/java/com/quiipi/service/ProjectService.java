package com.quiipi.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.quiipi.dto.*;
import com.quiipi.entity.Client;
import com.quiipi.entity.Invoice;
import com.quiipi.entity.Project;
import com.quiipi.entity.ProjectMilestone;
import com.quiipi.entity.enums.InvoiceStatus;
import com.quiipi.entity.enums.MilestoneStatus;
import com.quiipi.entity.enums.ProjectPriority;
import com.quiipi.entity.enums.ProjectStatus;
import com.quiipi.exception.BadRequestException;
import com.quiipi.exception.ResourceNotFoundException;
import com.quiipi.exception.UnauthorizedException;
import com.quiipi.mapper.ProjectMapper;
import com.quiipi.repository.ClientRepository;
import com.quiipi.repository.InvoiceRepository;
import com.quiipi.repository.ProjectMilestoneRepository;
import com.quiipi.repository.ProjectRepository;
import com.quiipi.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProjectService {
    
    private final ProjectRepository projectRepository;
    private final ClientRepository clientRepository;
    private final ProjectMilestoneRepository milestoneRepository;
    private final InvoiceRepository invoiceRepository;
    private final ProjectMapper projectMapper;
    private final FinancialService financialService;
    private final InvoiceService invoiceService;
    private final ObjectMapper objectMapper;
    
    // ============== Basic CRUD Operations ==============
    
    @Transactional
    public ProjectResponse createProject(ProjectCreateRequest request) {
        String userId = SecurityUtils.getCurrentUserId();
        log.info("Creating new project: {} for user: {}", request.getName(), userId);
        
        Client client = clientRepository.findById(request.getClientId())
                .orElseThrow(() -> new ResourceNotFoundException("Client not found with id: " + request.getClientId()));
        
        if (!client.getUserId().equals(userId)) {
            throw new UnauthorizedException("You don't have permission to access this client");
        }
        
        Project project = projectMapper.toEntity(request);
        project.setClient(client);
        project.setUserId(userId);
        project.setStatus(ProjectStatus.PLANNING);
        project.setPriority(request.getPriority() != null ? request.getPriority() : ProjectPriority.MEDIUM);
        
        Project savedProject = projectRepository.save(project);
        
        return getProjectResponse(savedProject);
    }
    
    @Transactional(readOnly = true)
    public ProjectResponse getProject(String id) {
        String userId = SecurityUtils.getCurrentUserId();
        Project project = findProjectByIdAndUser(id, userId);
        return getProjectResponse(project);
    }
    
    @Transactional(readOnly = true)
    public List<ProjectResponse> getAllProjects(String status, String clientId) {
        String userId = SecurityUtils.getCurrentUserId();
        List<Project> projects;
        
        if (clientId != null && !clientId.isEmpty()) {
            Client client = clientRepository.findById(clientId)
                    .orElseThrow(() -> new ResourceNotFoundException("Client not found with id: " + clientId));
            
            if (!client.getUserId().equals(userId)) {
                throw new UnauthorizedException("You don't have permission to access this client");
            }
            
            projects = projectRepository.findByUserIdAndClientId(userId, clientId);
        } else if (status != null && !status.isEmpty()) {
            projects = projectRepository.findByUserIdAndStatus(userId, ProjectStatus.valueOf(status));
        } else {
            projects = projectRepository.findByUserId(userId);
        }
        
        return projects.stream()
                .map(this::getProjectResponse)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public List<ProjectResponse> getProjectsByClient(String clientId) {
        String userId = SecurityUtils.getCurrentUserId();
        
        // Verify client ownership
        Client client = clientRepository.findById(clientId)
                .orElseThrow(() -> new ResourceNotFoundException("Client not found with id: " + clientId));
        
        if (!client.getUserId().equals(userId)) {
            throw new UnauthorizedException("You don't have permission to access this client");
        }
        
        List<Project> projects = projectRepository.findByUserIdAndClientId(userId, clientId);
        
        return projects.stream()
                .map(this::getProjectResponse)
                .collect(Collectors.toList());
    }
    
    @Transactional
    public ProjectResponse updateProject(String id, ProjectCreateRequest request) {
        String userId = SecurityUtils.getCurrentUserId();
        log.info("Updating project with id: {}", id);
        
        Project project = findProjectByIdAndUser(id, userId);
        projectMapper.updateEntity(request, project);
        
        if (request.getClientId() != null && !request.getClientId().equals(project.getClient().getId())) {
            Client client = clientRepository.findById(request.getClientId())
                    .orElseThrow(() -> new ResourceNotFoundException("Client not found with id: " + request.getClientId()));
            
            if (!client.getUserId().equals(userId)) {
                throw new UnauthorizedException("You don't have permission to access this client");
            }
            
            project.setClient(client);
        }
        
        Project updatedProject = projectRepository.save(project);
        
        return getProjectResponse(updatedProject);
    }
    
    @Transactional
    public ProjectResponse patchProject(String id, Map<String, Object> updates) {
        String userId = SecurityUtils.getCurrentUserId();
        log.info("Patching project with id: {}", id);
        
        Project project = findProjectByIdAndUser(id, userId);
        
        // Convert Map to ProjectPatchRequest for validation
        ProjectPatchRequest patchRequest = objectMapper.convertValue(updates, ProjectPatchRequest.class);
        
        // Apply updates
        if (patchRequest.getName() != null) {
            project.setName(patchRequest.getName());
        }
        if (patchRequest.getDescription() != null) {
            project.setDescription(patchRequest.getDescription());
        }
        if (patchRequest.getStartDate() != null) {
            project.setStartDate(patchRequest.getStartDate());
        }
        if (patchRequest.getDeadline() != null) {
            if (project.getStartDate() != null && patchRequest.getDeadline().isBefore(project.getStartDate())) {
                throw new BadRequestException("Deadline cannot be before start date");
            }
            project.setDeadline(patchRequest.getDeadline());
        }
        if (patchRequest.getStatus() != null) {
            ProjectStatus status = ProjectStatus.valueOf(patchRequest.getStatus());
            project.setStatus(status);
            if (status == ProjectStatus.COMPLETED && project.getCompletedDate() == null) {
                project.setCompletedDate(LocalDateTime.now());
            }
        }
        if (patchRequest.getPriority() != null) {
            project.setPriority(ProjectPriority.valueOf(patchRequest.getPriority()));
        }
        if (patchRequest.getEstimatedBudget() != null) {
            project.setEstimatedBudget(patchRequest.getEstimatedBudget());
        }
        if (patchRequest.getHourlyRate() != null) {
            project.setHourlyRate(patchRequest.getHourlyRate());
        }
        if (patchRequest.getRepositoryUrl() != null) {
            project.setRepositoryUrl(patchRequest.getRepositoryUrl());
        }
        if (patchRequest.getStagingUrl() != null) {
            project.setStagingUrl(patchRequest.getStagingUrl());
        }
        if (patchRequest.getProductionUrl() != null) {
            project.setProductionUrl(patchRequest.getProductionUrl());
        }
        if (patchRequest.getClientId() != null && !patchRequest.getClientId().equals(project.getClient().getId())) {
            Client client = clientRepository.findById(patchRequest.getClientId())
                    .orElseThrow(() -> new ResourceNotFoundException("Client not found with id: " + patchRequest.getClientId()));
            
            if (!client.getUserId().equals(userId)) {
                throw new UnauthorizedException("You don't have permission to access this client");
            }
            
            project.setClient(client);
        }
        
        Project updatedProject = projectRepository.save(project);
        
        return getProjectResponse(updatedProject);
    }
    
    @Transactional
    public void deleteProject(String id) {
        String userId = SecurityUtils.getCurrentUserId();
        log.info("Deleting project with id: {}", id);
        
        Project project = findProjectByIdAndUser(id, userId);
        
        // Check if project has invoices
        if (project.getInvoices() != null && !project.getInvoices().isEmpty()) {
            throw new BadRequestException("Cannot delete project with existing invoices");
        }
        
        projectRepository.delete(project);
    }
    
    @Transactional
    public ProjectResponse updateProjectStatus(String id, ProjectStatus status) {
        String userId = SecurityUtils.getCurrentUserId();
        log.info("Updating project status: {} for project: {}", status, id);
        
        Project project = findProjectByIdAndUser(id, userId);
        project.setStatus(status);
        
        if (status == ProjectStatus.COMPLETED) {
            project.setCompletedDate(LocalDateTime.now());
        }
        
        Project updatedProject = projectRepository.save(project);
        
        return getProjectResponse(updatedProject);
    }
    
    // ============== Milestone Management ==============
    
    @Transactional(readOnly = true)
    public List<MilestoneSummaryDto> getProjectMilestones(String projectId) {
        String userId = SecurityUtils.getCurrentUserId();
        Project project = findProjectByIdAndUser(projectId, userId);
        
        return project.getMilestones().stream()
                .map(projectMapper::toMilestoneSummary)
                .sorted(Comparator.comparing(MilestoneSummaryDto::getDueDate))
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public MilestoneSummaryDto getMilestone(String projectId, String milestoneId) {
        String userId = SecurityUtils.getCurrentUserId();
        Project project = findProjectByIdAndUser(projectId, userId);
        
        ProjectMilestone milestone = findMilestoneByIdAndProject(milestoneId, project);
        
        return projectMapper.toMilestoneSummary(milestone);
    }
    
    @Transactional
    public MilestoneSummaryDto addMilestone(String projectId, MilestoneCreateRequest request) {
        String userId = SecurityUtils.getCurrentUserId();
        log.info("Adding milestone to project: {}", projectId);
        
        Project project = findProjectByIdAndUser(projectId, userId);
        
        if (project.getStatus() == ProjectStatus.COMPLETED) {
            throw new BadRequestException("Cannot add milestones to a completed project");
        }
        
        ProjectMilestone milestone = new ProjectMilestone();
        milestone.setProject(project);
        milestone.setName(request.getName());
        milestone.setDescription(request.getDescription());
        milestone.setDueDate(request.getDueDate());
        milestone.setPaymentAmount(request.getPaymentAmount());
        milestone.setStatus(MilestoneStatus.PENDING);
        milestone.setUserId(userId);
        milestone.setInvoiceGenerated(false);
        
        ProjectMilestone savedMilestone = milestoneRepository.save(milestone);
        
        return projectMapper.toMilestoneSummary(savedMilestone);
    }
    
    @Transactional
    public MilestoneSummaryDto updateMilestone(String projectId, String milestoneId, MilestoneUpdateRequest request) {
        String userId = SecurityUtils.getCurrentUserId();
        log.info("Updating milestone: {} in project: {}", milestoneId, projectId);
        
        Project project = findProjectByIdAndUser(projectId, userId);
        ProjectMilestone milestone = findMilestoneByIdAndProject(milestoneId, project);
        
        if (milestone.getStatus() == MilestoneStatus.COMPLETED) {
            throw new BadRequestException("Cannot update a completed milestone");
        }
        
        if (request.getName() != null) {
            milestone.setName(request.getName());
        }
        if (request.getDescription() != null) {
            milestone.setDescription(request.getDescription());
        }
        if (request.getDueDate() != null) {
            milestone.setDueDate(request.getDueDate());
        }
        if (request.getPaymentAmount() != null) {
            milestone.setPaymentAmount(request.getPaymentAmount());
        }
        
        ProjectMilestone updatedMilestone = milestoneRepository.save(milestone);
        
        return projectMapper.toMilestoneSummary(updatedMilestone);
    }
    
    @Transactional
    public MilestoneSummaryDto patchMilestone(String projectId, String milestoneId, Map<String, Object> updates) {
        String userId = SecurityUtils.getCurrentUserId();
        log.info("Patching milestone: {} in project: {}", milestoneId, projectId);
        
        Project project = findProjectByIdAndUser(projectId, userId);
        ProjectMilestone milestone = findMilestoneByIdAndProject(milestoneId, project);
        
        if (milestone.getStatus() == MilestoneStatus.COMPLETED) {
            throw new BadRequestException("Cannot update a completed milestone");
        }
        
        // Convert Map to MilestonePatchRequest for validation
        MilestonePatchRequest patchRequest = objectMapper.convertValue(updates, MilestonePatchRequest.class);
        
        // Apply updates
        if (patchRequest.getName() != null) {
            milestone.setName(patchRequest.getName());
        }
        if (patchRequest.getDescription() != null) {
            milestone.setDescription(patchRequest.getDescription());
        }
        if (patchRequest.getDueDate() != null) {
            milestone.setDueDate(patchRequest.getDueDate());
        }
        if (patchRequest.getPaymentAmount() != null) {
            milestone.setPaymentAmount(patchRequest.getPaymentAmount());
        }
        if (patchRequest.getStatus() != null) {
            MilestoneStatus status = MilestoneStatus.valueOf(patchRequest.getStatus());
            milestone.setStatus(status);
            if (status == MilestoneStatus.COMPLETED && milestone.getCompletedDate() == null) {
                milestone.setCompletedDate(LocalDateTime.now());
                updateProjectActualCostFromMilestone(project, milestone);
            }
        }
        
        ProjectMilestone updatedMilestone = milestoneRepository.save(milestone);
        
        return projectMapper.toMilestoneSummary(updatedMilestone);
    }
    
    @Transactional
    public void deleteMilestone(String projectId, String milestoneId) {
        String userId = SecurityUtils.getCurrentUserId();
        log.info("Deleting milestone: {} from project: {}", milestoneId, projectId);
        
        Project project = findProjectByIdAndUser(projectId, userId);
        ProjectMilestone milestone = findMilestoneByIdAndProject(milestoneId, project);
        
        if (milestone.getStatus() == MilestoneStatus.COMPLETED) {
            throw new BadRequestException("Cannot delete a completed milestone");
        }
        
        if (milestone.isInvoiceGenerated()) {
            throw new BadRequestException("Cannot delete milestone with generated invoice");
        }
        
        milestoneRepository.delete(milestone);
    }
    
    @Transactional
    public InvoiceResponse generateInvoiceFromMilestone(String projectId, String milestoneId) {
        String userId = SecurityUtils.getCurrentUserId();
        log.info("Generating invoice from milestone: {}", milestoneId);
        
        Project project = findProjectByIdAndUser(projectId, userId);
        ProjectMilestone milestone = findMilestoneByIdAndProject(milestoneId, project);
        
        if (milestone.getStatus() != MilestoneStatus.COMPLETED) {
            throw new BadRequestException("Cannot generate invoice for incomplete milestone");
        }
        
        if (milestone.isInvoiceGenerated()) {
            throw new BadRequestException("Invoice already generated for this milestone");
        }
        
        // Create invoice from milestone
        InvoiceCreateRequest invoiceRequest = new InvoiceCreateRequest();
        invoiceRequest.setClientId(project.getClient().getId());
        invoiceRequest.setProjectId(projectId);
        invoiceRequest.setIssueDate(LocalDateTime.now());
        invoiceRequest.setDueDate(LocalDateTime.now().plusDays(30));
        invoiceRequest.setNotes("Invoice for milestone: " + milestone.getName());
        
        InvoiceItemRequest itemRequest = new InvoiceItemRequest();
        itemRequest.setDescription("Milestone: " + milestone.getName());
        itemRequest.setItemType("MILESTONE_PAYMENT");
        itemRequest.setQuantity(1);
        itemRequest.setUnitPrice(milestone.getPaymentAmount());
        itemRequest.setDiscountPercentage(BigDecimal.ZERO);
        itemRequest.setNotes("Payment for completed milestone: " + milestone.getName());
        
        invoiceRequest.setItems(List.of(itemRequest));
        
        InvoiceResponse invoiceResponse = invoiceService.createInvoice(invoiceRequest);
        
        // Mark milestone as invoiced
        milestone.setInvoiceGenerated(true);
        milestone.setInvoiceId(invoiceResponse.getId());
        milestoneRepository.save(milestone);
        
        return invoiceResponse;
    }
    
    // ============== Project Queries ==============
    
    @Transactional(readOnly = true)
    public List<ProjectResponse> searchProjects(String query) {
        String userId = SecurityUtils.getCurrentUserId();
        List<Project> projects = projectRepository.searchProjects(userId, query);
        
        return projects.stream()
                .map(this::getProjectResponse)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public List<ProjectResponse> getUpcomingDeadlines() {
        String userId = SecurityUtils.getCurrentUserId();
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime nextWeek = now.plusDays(7);
        
        List<Project> projects = projectRepository.findByDeadlineBetweenAndStatusNot(
                userId, now, nextWeek, ProjectStatus.COMPLETED);
        
        return projects.stream()
                .map(this::getProjectResponse)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public List<ProjectResponse> getOverdueProjects() {
        String userId = SecurityUtils.getCurrentUserId();
        LocalDateTime now = LocalDateTime.now();
        List<ProjectStatus> excludedStatuses = List.of(ProjectStatus.COMPLETED, ProjectStatus.CANCELLED);
        
        List<Project> projects = projectRepository.findOverdueProjects(userId, now, excludedStatuses);
        
        return projects.stream()
                .map(this::getProjectResponse)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public ProjectStatisticsDto getProjectStatistics() {
        String userId = SecurityUtils.getCurrentUserId();
        List<Project> allProjects = projectRepository.findByUserId(userId);
        
        long totalProjects = allProjects.size();
        long activeProjects = allProjects.stream()
                .filter(p -> p.getStatus() == ProjectStatus.IN_PROGRESS || p.getStatus() == ProjectStatus.PLANNING || p.getStatus() == ProjectStatus.ON_HOLD)
                .count();
        long completedProjects = allProjects.stream()
                .filter(p -> p.getStatus() == ProjectStatus.COMPLETED)
                .count();
        
        LocalDateTime now = LocalDateTime.now();
        long overdueProjects = allProjects.stream()
                .filter(p -> p.getDeadline() != null 
                        && p.getDeadline().isBefore(now) 
                        && p.getStatus() != ProjectStatus.COMPLETED 
                        && p.getStatus() != ProjectStatus.CANCELLED)
                .count();
        
        long upcomingDeadlines = allProjects.stream()
                .filter(p -> p.getDeadline() != null 
                        && p.getDeadline().isAfter(now) 
                        && p.getDeadline().isBefore(now.plusDays(7))
                        && p.getStatus() != ProjectStatus.COMPLETED)
                .count();
        
        BigDecimal totalEstimatedBudget = allProjects.stream()
                .map(Project::getEstimatedBudget)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        BigDecimal totalActualCost = allProjects.stream()
                .map(Project::getActualCost)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        BigDecimal totalPendingBalance = allProjects.stream()
                .map(p -> financialService.calculateProjectPendingBalance(p.getId()))
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        // Count by status
        ProjectStatusCountDto statusCounts = new ProjectStatusCountDto();
        statusCounts.setPlanning(countByStatus(allProjects, ProjectStatus.PLANNING));
        statusCounts.setInProgress(countByStatus(allProjects, ProjectStatus.IN_PROGRESS));
        statusCounts.setOnHold(countByStatus(allProjects, ProjectStatus.ON_HOLD));
        statusCounts.setCompleted(countByStatus(allProjects, ProjectStatus.COMPLETED));
        statusCounts.setCancelled(countByStatus(allProjects, ProjectStatus.CANCELLED));
        
        // Count by priority
        ProjectPriorityCountDto priorityCounts = new ProjectPriorityCountDto();
        priorityCounts.setLow(countByPriority(allProjects, ProjectPriority.LOW));
        priorityCounts.setMedium(countByPriority(allProjects, ProjectPriority.MEDIUM));
        priorityCounts.setHigh(countByPriority(allProjects, ProjectPriority.HIGH));
        priorityCounts.setCritical(countByPriority(allProjects, ProjectPriority.CRITICAL));
        
        return ProjectStatisticsDto.builder()
                .totalProjects(totalProjects)
                .activeProjects(activeProjects)
                .completedProjects(completedProjects)
                .overdueProjects(overdueProjects)
                .upcomingDeadlines(upcomingDeadlines)
                .totalEstimatedBudget(totalEstimatedBudget)
                .totalActualCost(totalActualCost)
                .totalPendingBalance(totalPendingBalance)
                .statusCounts(statusCounts)
                .priorityCounts(priorityCounts)
                .build();
    }
    
    @Transactional(readOnly = true)
    public ProjectDetailedStatisticsDto getProjectDetailedStatistics(String id) {
        String userId = SecurityUtils.getCurrentUserId();
        Project project = findProjectByIdAndUser(id, userId);
        
        long totalMilestones = project.getMilestones() != null ? project.getMilestones().size() : 0;
        long completedMilestones = project.getMilestones() != null ? 
                project.getMilestones().stream().filter(m -> m.getStatus() == MilestoneStatus.COMPLETED).count() : 0;
        long pendingMilestones = totalMilestones - completedMilestones;
        
        double milestoneCompletionPercentage = totalMilestones > 0 ? 
                (completedMilestones * 100.0) / totalMilestones : 0;
        
        BigDecimal totalMilestoneValue = project.getMilestones() != null ?
                project.getMilestones().stream()
                        .map(ProjectMilestone::getPaymentAmount)
                        .filter(Objects::nonNull)
                        .reduce(BigDecimal.ZERO, BigDecimal::add) : BigDecimal.ZERO;
        
        BigDecimal invoicedAmount = project.getInvoices() != null ?
                project.getInvoices().stream()
                        .map(com.quiipi.entity.Invoice::getTotalAmount)
                        .filter(Objects::nonNull)
                        .reduce(BigDecimal.ZERO, BigDecimal::add) : BigDecimal.ZERO;
        
        BigDecimal paidAmount = project.getInvoices() != null ?
                project.getInvoices().stream()
                        .map(com.quiipi.entity.Invoice::getAmountPaid)
                        .filter(Objects::nonNull)
                        .reduce(BigDecimal.ZERO, BigDecimal::add) : BigDecimal.ZERO;
        
        BigDecimal pendingAmount = invoicedAmount.subtract(paidAmount);
        
        long totalInvoices = project.getInvoices() != null ? project.getInvoices().size() : 0;
        long totalSubscriptions = project.getSubscriptions() != null ? project.getSubscriptions().size() : 0;
        
        long daysRemaining = 0;
        boolean isOverdue = false;
        if (project.getDeadline() != null) {
            LocalDateTime now = LocalDateTime.now();
            if (project.getDeadline().isBefore(now) && project.getStatus() != ProjectStatus.COMPLETED) {
                isOverdue = true;
                daysRemaining = 0;
            } else {
                daysRemaining = ChronoUnit.DAYS.between(now, project.getDeadline());
            }
        }
        
        List<MilestoneSummaryDto> upcomingMilestones = project.getMilestones() != null ?
                project.getMilestones().stream()
                        .filter(m -> m.getStatus() != MilestoneStatus.COMPLETED)
                        .map(projectMapper::toMilestoneSummary)
                        .sorted(Comparator.comparing(MilestoneSummaryDto::getDueDate))
                        .limit(5)
                        .collect(Collectors.toList()) : new ArrayList<>();
        
        return ProjectDetailedStatisticsDto.builder()
                .projectId(project.getId())
                .projectName(project.getName())
                .status(project.getStatus() != null ? project.getStatus().toString() : null)
                .priority(project.getPriority() != null ? project.getPriority().toString() : null)
                .totalMilestones(totalMilestones)
                .completedMilestones(completedMilestones)
                .pendingMilestones(pendingMilestones)
                .milestoneCompletionPercentage(milestoneCompletionPercentage)
                .totalMilestoneValue(totalMilestoneValue)
                .invoicedAmount(invoicedAmount)
                .paidAmount(paidAmount)
                .pendingAmount(pendingAmount)
                .totalInvoices(totalInvoices)
                .totalSubscriptions(totalSubscriptions)
                .startDate(project.getStartDate())
                .deadline(project.getDeadline())
                .completedDate(project.getCompletedDate())
                .daysRemaining(daysRemaining)
                .isOverdue(isOverdue)
                .upcomingMilestones(upcomingMilestones)
                .build();
    }
    
    @Transactional(readOnly = true)
    public ProjectTimelineDto getProjectTimeline(String id) {
        String userId = SecurityUtils.getCurrentUserId();
        Project project = findProjectByIdAndUser(id, userId);
        
        List<TimelineEventDto> events = new ArrayList<>();
        
        // Add project start event
        if (project.getStartDate() != null) {
            events.add(TimelineEventDto.builder()
                    .id(project.getId() + "-start")
                    .title("Project Started")
                    .description("Project: " + project.getName())
                    .date(project.getStartDate())
                    .type("PROJECT_START")
                    .build());
        }
        
        // Add milestone events
        if (project.getMilestones() != null) {
            project.getMilestones().forEach(milestone -> {
                events.add(TimelineEventDto.builder()
                        .id(milestone.getId())
                        .title("Milestone: " + milestone.getName())
                        .description(milestone.getDescription())
                        .date(milestone.getDueDate())
                        .type("MILESTONE")
                        .status(milestone.getStatus() != null ? milestone.getStatus().toString() : null)
                        .amount(milestone.getPaymentAmount())
                        .build());
                
                if (milestone.getCompletedDate() != null) {
                    events.add(TimelineEventDto.builder()
                            .id(milestone.getId() + "-complete")
                            .title("Milestone Completed: " + milestone.getName())
                            .date(milestone.getCompletedDate())
                            .type("MILESTONE_COMPLETE")
                            .amount(milestone.getPaymentAmount())
                            .build());
                }
            });
        }
        
        // Add invoice events
        if (project.getInvoices() != null) {
            project.getInvoices().forEach(invoice -> {
                events.add(TimelineEventDto.builder()
                        .id(invoice.getId())
                        .title("Invoice: " + invoice.getInvoiceNumber())
                        .date(invoice.getIssueDate())
                        .type("INVOICE")
                        .status(invoice.getStatus() != null ? invoice.getStatus().toString() : null)
                        .amount(invoice.getTotalAmount())
                        .build());
            });
        }
        
        // Add project deadline
        if (project.getDeadline() != null) {
            events.add(TimelineEventDto.builder()
                    .id(project.getId() + "-deadline")
                    .title("Project Deadline")
                    .date(project.getDeadline())
                    .type("DEADLINE")
                    .build());
        }
        
        // Add project completion
        if (project.getCompletedDate() != null) {
            events.add(TimelineEventDto.builder()
                    .id(project.getId() + "-complete")
                    .title("Project Completed")
                    .date(project.getCompletedDate())
                    .type("PROJECT_COMPLETE")
                    .build());
        }
        
        // Sort events by date
        events.sort(Comparator.comparing(TimelineEventDto::getDate));
        
        return ProjectTimelineDto.builder()
                .projectId(project.getId())
                .projectName(project.getName())
                .startDate(project.getStartDate())
                .deadline(project.getDeadline())
                .completedDate(project.getCompletedDate())
                .events(events)
                .build();
    }
    
    @Transactional(readOnly = true)
    public ProjectProgressDto getProjectProgress(String id) {
        String userId = SecurityUtils.getCurrentUserId();
        Project project = findProjectByIdAndUser(id, userId);
        
        // Milestone progress
        long totalMilestones = project.getMilestones() != null ? project.getMilestones().size() : 0;
        long completedMilestones = project.getMilestones() != null ?
                project.getMilestones().stream().filter(m -> m.getStatus() == MilestoneStatus.COMPLETED).count() : 0;
        
        double milestonePercentage = totalMilestones > 0 ? 
                (completedMilestones * 100.0) / totalMilestones : 0;
        
        BigDecimal completedValue = project.getMilestones() != null ?
                project.getMilestones().stream()
                        .filter(m -> m.getStatus() == MilestoneStatus.COMPLETED)
                        .map(ProjectMilestone::getPaymentAmount)
                        .filter(Objects::nonNull)
                        .reduce(BigDecimal.ZERO, BigDecimal::add) : BigDecimal.ZERO;
        
        BigDecimal totalValue = project.getMilestones() != null ?
                project.getMilestones().stream()
                        .map(ProjectMilestone::getPaymentAmount)
                        .filter(Objects::nonNull)
                        .reduce(BigDecimal.ZERO, BigDecimal::add) : BigDecimal.ZERO;
        
        MilestoneProgressDto milestoneProgress = new MilestoneProgressDto();
        milestoneProgress.setTotal(totalMilestones);
        milestoneProgress.setCompleted(completedMilestones);
        milestoneProgress.setPercentage(milestonePercentage);
        milestoneProgress.setCompletedValue(completedValue);
        milestoneProgress.setTotalValue(totalValue);
        
        // Time progress
        double timePercentage = 0;
        long totalDays = 0;
        long elapsedDays = 0;
        long remainingDays = 0;
        boolean isOverdue = false;
        
        if (project.getStartDate() != null && project.getDeadline() != null) {
            LocalDateTime now = LocalDateTime.now();
            totalDays = ChronoUnit.DAYS.between(project.getStartDate(), project.getDeadline());
            elapsedDays = ChronoUnit.DAYS.between(project.getStartDate(), now);
            
            if (elapsedDays < 0) elapsedDays = 0;
            if (elapsedDays > totalDays) elapsedDays = totalDays;
            
            remainingDays = totalDays - elapsedDays;
            timePercentage = totalDays > 0 ? (elapsedDays * 100.0) / totalDays : 0;
            
            isOverdue = now.isAfter(project.getDeadline()) && project.getStatus() != ProjectStatus.COMPLETED;
        }
        
        TimeProgressDto timeProgress = new TimeProgressDto();
        timeProgress.setStartDate(project.getStartDate());
        timeProgress.setDeadline(project.getDeadline());
        timeProgress.setTotalDays(totalDays);
        timeProgress.setElapsedDays(elapsedDays);
        timeProgress.setRemainingDays(remainingDays);
        timeProgress.setPercentage(timePercentage);
        timeProgress.setOverdue(isOverdue);
        
        // Budget progress
        double budgetPercentage = 0.0;
        BigDecimal remaining = BigDecimal.ZERO;
        double variance = 0.0;
        
        if (project.getEstimatedBudget() != null && project.getEstimatedBudget().compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal actual = project.getActualCost() != null ? project.getActualCost() : BigDecimal.ZERO;
            
            // Calculate percentage safely
            budgetPercentage = actual.multiply(BigDecimal.valueOf(100))
                    .divide(project.getEstimatedBudget(), 4, RoundingMode.HALF_UP)
                    .doubleValue();
            
            remaining = project.getEstimatedBudget().subtract(actual);
            variance = actual.subtract(project.getEstimatedBudget()).doubleValue();
        }
        
        BudgetProgressDto budgetProgress = new BudgetProgressDto();
        budgetProgress.setEstimated(project.getEstimatedBudget());
        budgetProgress.setActual(project.getActualCost() != null ? project.getActualCost() : BigDecimal.ZERO);
        budgetProgress.setRemaining(remaining);
        budgetProgress.setPercentage(budgetPercentage);
        budgetProgress.setVariance(variance);
        
        // Overall progress (weighted average)
        double overallProgress = 0;
        if (project.getStatus() == ProjectStatus.COMPLETED) {
            overallProgress = 100;
        } else if (project.getStatus() == ProjectStatus.CANCELLED) {
            overallProgress = 0;
        } else {
            // Weight: 40% milestone, 30% time, 30% budget
            overallProgress = (milestonePercentage * 0.4) + (timePercentage * 0.3) + (budgetPercentage * 0.3);
        }
        
        return ProjectProgressDto.builder()
                .projectId(project.getId())
                .projectName(project.getName())
                .overallProgress(overallProgress)
                .milestoneProgress(milestoneProgress)
                .timeProgress(timeProgress)
                .budgetProgress(budgetProgress)
                .build();
    }
    
    // ============== Helper Methods ==============
    
    private Project findProjectByIdAndUser(String id, String userId) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + id));
        
        if (!project.getUserId().equals(userId)) {
            throw new UnauthorizedException("You don't have permission to access this project");
        }
        
        return project;
    }
    
    private ProjectMilestone findMilestoneByIdAndProject(String milestoneId, Project project) {
        return project.getMilestones().stream()
                .filter(m -> m.getId().equals(milestoneId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Milestone not found with id: " + milestoneId));
    }
    
    private void updateProjectActualCostFromMilestone(Project project, ProjectMilestone milestone) {
        if (milestone.getPaymentAmount() != null) {
            BigDecimal currentActualCost = project.getActualCost() != null ? project.getActualCost() : BigDecimal.ZERO;
            project.setActualCost(currentActualCost.add(milestone.getPaymentAmount()));
            projectRepository.save(project);
        }
    }
    
    private long countByStatus(List<Project> projects, ProjectStatus status) {
        return projects.stream()
                .filter(p -> p.getStatus() == status)
                .count();
    }
    
    private long countByPriority(List<Project> projects, ProjectPriority priority) {
        return projects.stream()
                .filter(p -> p.getPriority() == priority)
                .count();
    }
    
    private ProjectResponse getProjectResponse(Project project) {
        ProjectResponse response = projectMapper.toResponse(project);
        
        BigDecimal pendingBalance = financialService.calculateProjectPendingBalance(project.getId());
        response.setPendingBalance(pendingBalance != null ? pendingBalance : BigDecimal.ZERO);
        
        if (project.getSubscriptions() != null) {
            response.setSubscriptions(
                project.getSubscriptions().stream()
                        .map(projectMapper::toSubscriptionSummary)
                        .collect(Collectors.toList())
            );
        }
        
        if (project.getInvoices() != null) {
            response.setInvoices(
                project.getInvoices().stream()
                        .map(projectMapper::toInvoiceSummary)
                        .collect(Collectors.toList())
            );
        }
        
        if (project.getMilestones() != null) {
            response.setMilestones(
                project.getMilestones().stream()
                        .map(projectMapper::toMilestoneSummary)
                        .collect(Collectors.toList())
            );
        }
        
        return response;
    }
}