package com.quiipi.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class SubscriptionRenewalRequest {
    private String subscriptionId;
    private LocalDateTime newExpiryDate;
    private BigDecimal renewalCost;
    private String notes;
}
