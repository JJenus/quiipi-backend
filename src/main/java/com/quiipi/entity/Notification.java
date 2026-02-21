package com.quiipi.entity;

import com.quiipi.entity.enums.NotificationType;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.time.LocalDateTime; 

@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "notifications")
@Data
public class Notification extends BaseTenantEntity {
    
    @Enumerated(EnumType.STRING)
    private NotificationType type;
    
    private String title;
    
    private String message;
    
    @Column(name = "related_entity_id")
    private String relatedEntityId;
    
    @Column(name = "related_entity_type")
    private String relatedEntityType;
    
    @Column(name = "is_read")
    private boolean isRead;
    
    @Column(name = "is_email_sent")
    private boolean isEmailSent;
    
    @Column(name = "read_at")
    private LocalDateTime readAt;
}