package com.quiipi.repository;

import com.quiipi.entity.Subscription;
import com.quiipi.entity.enums.SubscriptionStatus;
import com.quiipi.entity.enums.SubscriptionType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface SubscriptionRepository extends JpaRepository<Subscription, String> {
    
    List<Subscription> findByUserId(String userId);
    
    List<Subscription> findByUserIdAndProjectId(String userId, String projectId);
    
    List<Subscription> findByUserIdAndClientId(String userId, String clientId);
    
    List<Subscription> findByUserIdAndType(String userId, SubscriptionType type);
    
    List<Subscription> findByUserIdAndStatus(String userId, SubscriptionStatus status);
    
        @Query("SELECT s FROM Subscription s WHERE s.expiryDate < :date AND s.status = :status")
    List<Subscription> findExpiredSubscriptions(@Param("date") LocalDateTime date, 
                                                @Param("status") SubscriptionStatus status);
    
    @Query("SELECT s FROM Subscription s WHERE s.expiryDate <= :threshold AND s.status = :status")
    List<Subscription> findSubscriptionsExpiringBefore(@Param("threshold") LocalDateTime threshold, 
                                                       @Param("status") SubscriptionStatus status);
    
    @Query("SELECT s FROM Subscription s WHERE s.expiryDate BETWEEN :start AND :end")
    List<Subscription> findByExpiryDateBetween(@Param("start") LocalDateTime start, 
                                               @Param("end") LocalDateTime end);
    
    @Query("SELECT s FROM Subscription s WHERE s.userId = :userId AND s.expiryDate BETWEEN :start AND :end")
    List<Subscription> findByExpiryDateBetween(@Param("userId") String userId,
                                               @Param("start") LocalDateTime start, 
                                               @Param("end") LocalDateTime end);
    
    @Query("SELECT s FROM Subscription s WHERE s.userId = :userId AND s.expiryDate < :date AND s.status = :status")
    List<Subscription> findExpiredSubscriptions(@Param("userId") String userId,
                                                @Param("date") LocalDateTime date, 
                                                @Param("status") SubscriptionStatus status);
    
    @Query("SELECT s FROM Subscription s WHERE s.userId = :userId AND s.type = :type AND s.expiryDate <= :date")
    List<Subscription> findExpiringDomains(@Param("userId") String userId,
                                           @Param("type") SubscriptionType type, 
                                           @Param("date") LocalDateTime date);
                                           
                                           
}