package com.quiipi.service;

import com.quiipi.entity.Invoice;
import com.quiipi.entity.Notification;
import com.quiipi.entity.Project;
import com.quiipi.entity.Subscription;
import com.quiipi.entity.enums.NotificationType;
import com.quiipi.repository.NotificationRepository;
import com.quiipi.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {
    
    private final NotificationRepository notificationRepository;
    
    @Transactional
    public void createExpiryNotification(Subscription subscription, int daysUntilExpiry) {
        String title = "Subscription Expiring Soon";
        String message = String.format("Subscription '%s' for %s will expire in %d days",
                subscription.getName(),
                subscription.getClient() != null ? subscription.getClient().getCompanyName() : "Unknown",
                daysUntilExpiry);
        
        Notification notification = new Notification();
        notification.setType(NotificationType.SUBSCRIPTION_EXPIRY);
        notification.setTitle(title);
        notification.setMessage(message);
        notification.setRelatedEntityId(subscription.getId());
        notification.setRelatedEntityType("SUBSCRIPTION");
        notification.setUserId(subscription.getUserId());
        notification.setRead(false);
        notification.setEmailSent(false);
        
        notificationRepository.save(notification);
        
        log.info("Created expiry notification for subscription: {}", subscription.getId());
    }
    
    @Transactional
    public void createRenewalNotification(Subscription subscription) {
        String title = "Subscription Renewed";
        String message = String.format("Subscription '%s' has been renewed until %s",
                subscription.getName(),
                subscription.getExpiryDate().toLocalDate().toString());
        
        Notification notification = new Notification();
        notification.setType(NotificationType.SUBSCRIPTION_EXPIRY);
        notification.setTitle(title);
        notification.setMessage(message);
        notification.setRelatedEntityId(subscription.getId());
        notification.setRelatedEntityType("SUBSCRIPTION");
        notification.setUserId(subscription.getUserId());
        notification.setRead(false);
        notification.setEmailSent(false);
        
        notificationRepository.save(notification);
    }
    
    @Transactional
    public void createDeadlineNotification(Project project) {
        String title = "Project Deadline Approaching";
        String message = String.format("Project '%s' for %s is due on %s",
                project.getName(),
                project.getClient().getCompanyName(),
                project.getDeadline().toLocalDate().toString());
        
        Notification notification = new Notification();
        notification.setType(NotificationType.PROJECT_DEADLINE);
        notification.setTitle(title);
        notification.setMessage(message);
        notification.setRelatedEntityId(project.getId());
        notification.setRelatedEntityType("PROJECT");
        notification.setUserId(project.getUserId());
        notification.setRead(false);
        notification.setEmailSent(false);
        
        notificationRepository.save(notification);
    }
    
    @Transactional
    public void createOverdueNotification(Invoice invoice) {
        String title = "Invoice Overdue";
        String message = String.format("Invoice %s for %s is overdue by %d days. Amount due: %s",
                invoice.getInvoiceNumber(),
                invoice.getClient().getCompanyName(),
                invoice.getDaysOverdue(),
                invoice.getPendingBalance());
        
        Notification notification = new Notification();
        notification.setType(NotificationType.INVOICE_OVERDUE);
        notification.setTitle(title);
        notification.setMessage(message);
        notification.setRelatedEntityId(invoice.getId());
        notification.setRelatedEntityType("INVOICE");
        notification.setUserId(invoice.getUserId());
        notification.setRead(false);
        notification.setEmailSent(false);
        
        notificationRepository.save(notification);
    }
    
    @Transactional(readOnly = true)
    public List<Notification> getUserNotifications(String userId) {
        return notificationRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }
    
    @Transactional(readOnly = true)
    public List<Notification> getUnreadNotifications(String userId) {
        return notificationRepository.findByUserIdAndIsReadFalse(userId);
    }
    
    @Transactional(readOnly = true)
    public long getUnreadCount(String userId) {
        return notificationRepository.countUnreadByUserId(userId);
    }
    
    @Transactional
    public void markAsRead(String notificationId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new RuntimeException("Notification not found"));
        notification.setRead(true);
        notification.setReadAt(LocalDateTime.now());
        notificationRepository.save(notification);
    }
    
    @Transactional
    public void markAllAsRead(String userId) {
        notificationRepository.markAllAsRead(userId);
    }
    
    @Transactional
    public void deleteNotification(String id) {
        notificationRepository.deleteById(id);
    }
} 