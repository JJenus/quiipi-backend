package com.quiipi.dto;

import com.quiipi.entity.enums.BillingCycle;
import com.quiipi.entity.enums.SubscriptionStatus;
import com.quiipi.entity.enums.SubscriptionType;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

@Data
public class SubscriptionResponse {
    private String id;
    private String name;
    private SubscriptionType type;
    private String provider;
    private ProjectSummaryDto project;
    private ClientSummaryDto client;
    private String domainName;
    private String hostingPlan;
    private BigDecimal cost;
    private String currency;
    private BillingCycle billingCycle;
    private LocalDateTime purchaseDate;
    private LocalDateTime startDate;
    private LocalDateTime expiryDate;
    private SubscriptionStatus status;
    private boolean autoRenew;
    private String renewalUrl;
    private String notes;
    
    public int getDaysUntilExpiry() {
        if (expiryDate == null) return 0;
        return (int) ChronoUnit.DAYS.between(LocalDateTime.now(), expiryDate);
    }
    
    public boolean isExpiringSoon() {
        int days = getDaysUntilExpiry();
        return days > 0 && days <= 30;
    }
    
    public String getExpiryStatus() {
        int days = getDaysUntilExpiry();
        if (days < 0) return "EXPIRED";
        if (days <= 7) return "CRITICAL";
        if (days <= 15) return "WARNING";
        if (days <= 30) return "EXPIRING_SOON";
        return "HEALTHY";
    }
}
