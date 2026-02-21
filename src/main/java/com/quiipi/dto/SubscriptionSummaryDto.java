package com.quiipi.dto;

import com.quiipi.entity.enums.SubscriptionStatus;
import com.quiipi.entity.enums.SubscriptionType;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class SubscriptionSummaryDto {
    private String id;
    private String name;
    private SubscriptionType type;
    private String provider;
    private BigDecimal cost;
    private String currency;
    private LocalDateTime expiryDate;
    private SubscriptionStatus status;
}
