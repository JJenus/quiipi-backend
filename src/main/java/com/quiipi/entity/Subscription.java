package com.quiipi.entity;

import com.quiipi.entity.enums.BillingCycle;
import com.quiipi.entity.enums.SubscriptionStatus;
import com.quiipi.entity.enums.SubscriptionType;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "subscriptions")
@Data
public class Subscription extends BaseTenantEntity {
    
    @Column(nullable = false)
    private String name;
    
    @Enumerated(EnumType.STRING)
    private SubscriptionType type;
    
    private String provider;
    
    @Column(name = "provider_account_id")
    private String providerAccountId;
    
    @ManyToOne
    @JoinColumn(name = "project_id")
    private Project project;
    
    @ManyToOne
    @JoinColumn(name = "client_id")
    private Client client;
    
    @Column(name = "domain_name")
    private String domainName;
    
    @Column(name = "hosting_plan")
    private String hostingPlan;
    
    @Column(precision = 19, scale = 2)
    private BigDecimal cost;
    
    private String currency;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "billing_cycle")
    private BillingCycle billingCycle;
    
    @Column(name = "purchase_date")
    private LocalDateTime purchaseDate;
    
    @Column(name = "start_date")
    private LocalDateTime startDate;
    
    @Column(name = "expiry_date")
    private LocalDateTime expiryDate;
    
    @Enumerated(EnumType.STRING)
    private SubscriptionStatus status;
    
    @Column(name = "auto_renew")
    private boolean autoRenew;
    
    @Column(name = "renewal_url")
    private String renewalUrl;
    
    @Column(name = "login_credentials")
    private String loginCredentials;
    
    private String notes;
    
    @Column(name = "notify_days_before")
    private int notifyDaysBefore;
    
    @Column(name = "notification_sent_30d")
    private boolean notificationSent30d;
    
    @Column(name = "notification_sent_15d")
    private boolean notificationSent15d;
    
    @Column(name = "notification_sent_7d")
    private boolean notificationSent7d;
    
    @Column(name = "notification_sent_1d")
    private boolean notificationSent1d;
    
    public int getDaysUntilExpiry() {
        if (expiryDate == null) return 0;
        return (int) java.time.temporal.ChronoUnit.DAYS.between(java.time.LocalDateTime.now(), expiryDate);
    }
}