// package com.quiipi.scheduler;

// import com.quiipi.entity.Subscription;
// import com.quiipi.repository.SubscriptionRepository;
// import com.quiipi.service.NotificationService;
// import lombok.RequiredArgsConstructor;
// import lombok.extern.slf4j.Slf4j;
// import org.springframework.scheduling.annotation.Scheduled;
// import org.springframework.stereotype.Component;
// import org.springframework.transaction.annotation.Transactional;

// import java.time.LocalDateTime;
// import java.time.temporal.ChronoUnit;
// import java.util.List;

// @Component
// @RequiredArgsConstructor
// @Slf4j
// public class SubscriptionExpiryScheduler {
    
//     private final SubscriptionRepository subscriptionRepository;
//     private final NotificationService notificationService;
    
//     @Scheduled(cron = "${app.scheduler.expiry-check}")
//     @Transactional
//     public void checkExpiringSubscriptions() {
//         log.info("Running subscription expiry check");
        
//         LocalDateTime now = LocalDateTime.now();
//         LocalDateTime thirtyDaysLater = now.plusDays(30);
        
//         // Check subscriptions expiring in next 30 days
//         List<Subscription> expiringSoon = subscriptionRepository
//                 .findByExpiryDateBetween(now, thirtyDaysLater);
        
//         for (Subscription subscription : expiringSoon) {
//             int daysUntilExpiry = (int) ChronoUnit.DAYS.between(now.toLocalDate(), subscription.getExpiryDate().toLocalDate());
            
//             // Check if notification should be sent based on notifyDaysBefore
//             if (shouldSendNotification(subscription, daysUntilExpiry)) {
//                 notificationService.createExpiryNotification(subscription, daysUntilExpiry);
//                 updateNotificationFlags(subscription, daysUntilExpiry);
//                 subscriptionRepository.save(subscription);
                
//                 log.info("Created expiry notification for subscription: {} ({} days remaining)", 
//                         subscription.getName(), daysUntilExpiry);
//             }
//         }
        
//         // Check for expired subscriptions
//         List<Subscription> expired = subscriptionRepository.findExpiredSubscriptions(now, 
//                 com.quiipi.entity.enums.SubscriptionStatus.ACTIVE);
        
//         for (Subscription subscription : expired) {
//             subscription.setStatus(com.quiipi.entity.enums.SubscriptionStatus.EXPIRED);
//             subscriptionRepository.save(subscription);
            
//             log.info("Marked subscription {} as expired", subscription.getName());
//         }
//     }
    
//     private boolean shouldSendNotification(Subscription subscription, int daysUntilExpiry) {
//         // Check if notification hasn't been sent for this threshold
//         if (daysUntilExpiry <= 1 && !subscription.isNotificationSent1d()) return true;
//         if (daysUntilExpiry <= 7 && !subscription.isNotificationSent7d()) return true;
//         if (daysUntilExpiry <= 15 && !subscription.isNotificationSent15d()) return true;
//         if (daysUntilExpiry <= 30 && !subscription.isNotificationSent30d()) return true;
//         return false;
//     }
    
//     private void updateNotificationFlags(Subscription subscription, int daysUntilExpiry) {
//         if (daysUntilExpiry <= 30) subscription.setNotificationSent30d(true);
//         if (daysUntilExpiry <= 15) subscription.setNotificationSent15d(true);
//         if (daysUntilExpiry <= 7) subscription.setNotificationSent7d(true);
//         if (daysUntilExpiry <= 1) subscription.setNotificationSent1d(true);
//     }
// }
