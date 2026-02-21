package com.quiipi.service;

import com.quiipi.dto.*;
import com.quiipi.entity.Client;
import com.quiipi.entity.Project;
import com.quiipi.entity.Subscription;
import com.quiipi.entity.enums.SubscriptionStatus;
import com.quiipi.entity.enums.SubscriptionType;
import com.quiipi.exception.ResourceNotFoundException;
import com.quiipi.exception.UnauthorizedException;
import com.quiipi.mapper.SubscriptionMapper;
import com.quiipi.repository.ClientRepository;
import com.quiipi.repository.ProjectRepository;
import com.quiipi.repository.SubscriptionRepository;
import com.quiipi.util.EncryptionUtil;
import com.quiipi.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class SubscriptionService {
    
    private final SubscriptionRepository subscriptionRepository;
    private final ProjectRepository projectRepository;
    private final ClientRepository clientRepository;
    private final SubscriptionMapper subscriptionMapper;
    private final EncryptionUtil encryptionUtil;
    private final NotificationService notificationService;
    
    @Transactional
    public SubscriptionResponse createSubscription(SubscriptionCreateRequest request) {
        String userId = SecurityUtils.getCurrentUserId();
        log.info("Creating new subscription: {} for user: {}", request.getName(), userId);
        
        Subscription subscription = subscriptionMapper.toEntity(request);
        
        // Set relationships with ownership validation
        if (request.getProjectId() != null && !request.getProjectId().isEmpty()) {
            Project project = projectRepository.findById(request.getProjectId())
                    .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + request.getProjectId()));
            
            // Validate project belongs to current user
            if (!project.getUserId().equals(userId)) {
                throw new UnauthorizedException("You don't have permission to access this project");
            }
            
            subscription.setProject(project);
            subscription.setClient(project.getClient());
        } else if (request.getClientId() != null && !request.getClientId().isEmpty()) {
            Client client = clientRepository.findById(request.getClientId())
                    .orElseThrow(() -> new ResourceNotFoundException("Client not found with id: " + request.getClientId()));
            
            // Validate client belongs to current user
            if (!client.getUserId().equals(userId)) {
                throw new UnauthorizedException("You don't have permission to access this client");
            }
            
            subscription.setClient(client);
        }
        
        // Encrypt sensitive data
        if (request.getLoginCredentials() != null && !request.getLoginCredentials().isEmpty()) {
            subscription.setLoginCredentials(encryptionUtil.encrypt(request.getLoginCredentials()));
        }
        
        subscription.setUserId(userId);
        subscription.setStatus(SubscriptionStatus.ACTIVE);
        
        Subscription savedSubscription = subscriptionRepository.save(subscription);
        
        return getSubscriptionResponse(savedSubscription);
    }
    
    @Transactional(readOnly = true)
    public SubscriptionResponse getSubscription(String id) {
        String userId = SecurityUtils.getCurrentUserId();
        Subscription subscription = findSubscriptionByIdAndUser(id, userId);
        return getSubscriptionResponse(subscription);
    }
    
    @Transactional(readOnly = true)
    public List<SubscriptionResponse> getAllSubscriptions(String type, String status) {
        String userId = SecurityUtils.getCurrentUserId();
        List<Subscription> subscriptions;
        
        if (type != null && !type.isEmpty()) {
            subscriptions = subscriptionRepository.findByUserIdAndType(userId, SubscriptionType.valueOf(type));
        } else if (status != null && !status.isEmpty()) {
            subscriptions = subscriptionRepository.findByUserIdAndStatus(userId, SubscriptionStatus.valueOf(status));
        } else {
            subscriptions = subscriptionRepository.findByUserId(userId);
        }
        
        return subscriptions.stream()
                .map(this::getSubscriptionResponse)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public List<SubscriptionResponse> getSubscriptionsByClient(String clientId) {
        String userId = SecurityUtils.getCurrentUserId();
        
        // Verify client ownership
        Client client = clientRepository.findById(clientId)
                .orElseThrow(() -> new ResourceNotFoundException("Client not found with id: " + clientId));
        
        if (!client.getUserId().equals(userId)) {
            throw new UnauthorizedException("You don't have permission to access this client");
        }
        
        List<Subscription> subscriptions = subscriptionRepository.findByUserIdAndClientId(userId, clientId);
        
        return subscriptions.stream()
                .map(this::getSubscriptionResponse)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public List<SubscriptionResponse> getSubscriptionsByProject(String projectId) {
        String userId = SecurityUtils.getCurrentUserId();
        
        // Verify project ownership
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + projectId));
        
        if (!project.getUserId().equals(userId)) {
            throw new UnauthorizedException("You don't have permission to access this project");
        }
        
        List<Subscription> subscriptions = subscriptionRepository.findByUserIdAndProjectId(userId, projectId);
        
        return subscriptions.stream()
                .map(this::getSubscriptionResponse)
                .collect(Collectors.toList());
    }
    
    @Transactional
    public SubscriptionResponse updateSubscription(String id, SubscriptionCreateRequest request) {
        String userId = SecurityUtils.getCurrentUserId();
        log.info("Updating subscription with id: {}", id);
        
        Subscription subscription = findSubscriptionByIdAndUser(id, userId);
        subscriptionMapper.updateEntity(request, subscription);
        
        if (request.getLoginCredentials() != null && !request.getLoginCredentials().isEmpty()) {
            subscription.setLoginCredentials(encryptionUtil.encrypt(request.getLoginCredentials()));
        }
        
        Subscription updatedSubscription = subscriptionRepository.save(subscription);
        
        return getSubscriptionResponse(updatedSubscription);
    }
    
    @Transactional
    public void deleteSubscription(String id) {
        String userId = SecurityUtils.getCurrentUserId();
        log.info("Deleting subscription with id: {}", id);
        
        Subscription subscription = findSubscriptionByIdAndUser(id, userId);
        subscriptionRepository.delete(subscription);
    }
    
    @Transactional
    public SubscriptionResponse renewSubscription(SubscriptionRenewalRequest request) {
        String userId = SecurityUtils.getCurrentUserId();
        log.info("Renewing subscription with id: {}", request.getSubscriptionId());
        
        Subscription subscription = findSubscriptionByIdAndUser(request.getSubscriptionId(), userId);
        
        // Update subscription details
        subscription.setExpiryDate(request.getNewExpiryDate());
        if (request.getRenewalCost() != null) {
            subscription.setCost(request.getRenewalCost());
        }
        
        // Reset notification flags
        subscription.setNotificationSent30d(false);
        subscription.setNotificationSent15d(false);
        subscription.setNotificationSent7d(false);
        subscription.setNotificationSent1d(false);
        
        subscription.setStatus(SubscriptionStatus.ACTIVE);
        
        Subscription updatedSubscription = subscriptionRepository.save(subscription);
        
        // Create notification for renewal
        notificationService.createRenewalNotification(updatedSubscription);
        
        return getSubscriptionResponse(updatedSubscription);
    }
    
    @Transactional(readOnly = true)
    public List<SubscriptionResponse> getExpiringSubscriptions(int days) {
        String userId = SecurityUtils.getCurrentUserId();
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime threshold = now.plusDays(days);
        
        List<Subscription> subscriptions = subscriptionRepository.findByExpiryDateBetween(userId, now, threshold);
        
        return subscriptions.stream()
                .map(this::getSubscriptionResponse)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public List<SubscriptionResponse> getExpiredSubscriptions() {
        String userId = SecurityUtils.getCurrentUserId();
        List<Subscription> subscriptions = subscriptionRepository.findExpiredSubscriptions(
                userId, LocalDateTime.now(), SubscriptionStatus.ACTIVE);
        
        return subscriptions.stream()
                .map(this::getSubscriptionResponse)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public List<SubscriptionResponse> getDomainSubscriptions() {
        String userId = SecurityUtils.getCurrentUserId();
        List<Subscription> subscriptions = subscriptionRepository.findByUserIdAndType(userId, SubscriptionType.DOMAIN);
        
        return subscriptions.stream()
                .map(this::getSubscriptionResponse)
                .collect(Collectors.toList());
    }
    
    @Transactional
    public void triggerExpiryNotification(String id) {
        String userId = SecurityUtils.getCurrentUserId();
        Subscription subscription = findSubscriptionByIdAndUser(id, userId);
        notificationService.createExpiryNotification(subscription, subscription.getDaysUntilExpiry());
    }
    
    private Subscription findSubscriptionByIdAndUser(String id, String userId) {
        Subscription subscription = subscriptionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Subscription not found with id: " + id));
        
        // Verify ownership
        if (!subscription.getUserId().equals(userId)) {
            throw new UnauthorizedException("You don't have permission to access this subscription");
        }
        
        return subscription;
    }
    
    private SubscriptionResponse getSubscriptionResponse(Subscription subscription) {
        SubscriptionResponse response = subscriptionMapper.toResponse(subscription);
        
        // Decrypt sensitive data if needed
        if (subscription.getLoginCredentials() != null) {
            // Don't include in response by default for security
            // response.setLoginCredentials(encryptionUtil.decrypt(subscription.getLoginCredentials()));
        }
        
        return response;
    }
}