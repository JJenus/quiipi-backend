package com.quiipi.dto;

import lombok.Data;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

@Data
public class ExpiringItemDto {
    private String id;
    private String type;
    private String name;
    private String relatedTo;
    private LocalDateTime expiryDate;
    
    public int getDaysLeft() {
        if (expiryDate == null) return 0;
        return (int) ChronoUnit.DAYS.between(LocalDateTime.now(), expiryDate);
    }
    
    public String getStatus() {
        int days = getDaysLeft();
        if (days < 0) return "EXPIRED";
        if (days <= 7) return "CRITICAL";
        if (days <= 15) return "WARNING";
        return "HEALTHY";
    }
    
    public String getAction() {
        if ("PROJECT_DEADLINE".equals(type)) {
            return "COMPLETE";
        }
        return "RENEW";
    }
}
