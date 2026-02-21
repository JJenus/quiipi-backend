package com.quiipi.service;

import com.quiipi.dto.*;
import com.quiipi.entity.Client;
import com.quiipi.entity.Project;
import com.quiipi.entity.ProjectMilestone;
import com.quiipi.entity.enums.ProjectStatus;
import com.quiipi.exception.ResourceNotFoundException;
import com.quiipi.exception.UnauthorizedException;
import com.quiipi.mapper.ProjectMapper;
import com.quiipi.repository.ClientRepository;
import com.quiipi.repository.ProjectMilestoneRepository;
import com.quiipi.repository.ProjectRepository;
import com.quiipi.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProjectService {
    
    private final ProjectRepository projectRepository;
    private final ClientRepository clientRepository;
    private final ProjectMilestoneRepository milestoneRepository;
    private final ProjectMapper projectMapper;
    private final FinancialService financialService;
    
    @Transactional
    public ProjectResponse createProject(ProjectCreateRequest request) {
        String userId = SecurityUtils.getCurrentUserId();
        log.info("Creating new project: {} for user: {}", request.getName(), userId);
        
        Client client = clientRepository.findById(request.getClientId())
                .orElseThrow(() -> new ResourceNotFoundException("Client not found with id: " + request.getClientId()));
        
        // Verify client ownership
        if (!client.getUserId().equals(userId)) {
            throw new UnauthorizedException("You don't have permission to access this client");
        }
        
        Project project = projectMapper.toEntity(request);
        project.setClient(client);
        project.setUserId(userId);
        project.setStatus(ProjectStatus.PLANNING);
        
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
            // Verify client ownership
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
            
            // Verify new client ownership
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
    
    @Transactional
    public ProjectMilestone addMilestone(String projectId, MilestoneSummaryDto milestoneDto) {
        String userId = SecurityUtils.getCurrentUserId();
        log.info("Adding milestone to project: {}", projectId);
        
        Project project = findProjectByIdAndUser(projectId, userId);
        
        ProjectMilestone milestone = new ProjectMilestone();
        milestone.setProject(project);
        milestone.setName(milestoneDto.getName());
        milestone.setDescription(milestoneDto.getDescription());
        milestone.setDueDate(milestoneDto.getDueDate());
        milestone.setPaymentAmount(milestoneDto.getPaymentAmount());
        milestone.setStatus(com.quiipi.entity.enums.MilestoneStatus.PENDING);
        milestone.setUserId(userId);
        
        return milestoneRepository.save(milestone);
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
    
    private Project findProjectByIdAndUser(String id, String userId) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + id));
        
        // Verify ownership
        if (!project.getUserId().equals(userId)) {
            throw new UnauthorizedException("You don't have permission to access this project");
        }
        
        return project;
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