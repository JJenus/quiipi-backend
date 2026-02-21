package com.quiipi.dto;

import com.quiipi.entity.enums.BillingCycle;
import com.quiipi.entity.enums.SubscriptionType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class SubscriptionCreateRequest {
    @NotBlank(message = "Subscription name is required")
    private String name;
    
    @NotNull(message = "Subscription type is required")
    private SubscriptionType type;
    
    private String provider;
    
    private String projectId;
    
    private String clientId;
    
    private String domainName;
    
    private String hostingPlan;
    
    private BigDecimal cost;
    
    private String currency;
    
    private BillingCycle billingCycle;
    
    private LocalDateTime purchaseDate;
    
    private LocalDateTime startDate;
    
    @NotNull(message = "Expiry date is required")
    private LocalDateTime expiryDate;
    
    private boolean autoRenew;
    
    private String renewalUrl;
    
    private String loginCredentials;
    
    private String notes;
    
    private int notifyDaysBefore = 30;
}
