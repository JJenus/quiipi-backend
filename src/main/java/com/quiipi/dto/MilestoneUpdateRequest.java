package com.quiipi.dto;

import jakarta.validation.constraints.Positive;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class MilestoneUpdateRequest {
    private String name;
    private String description;
    private LocalDateTime dueDate;
    
    @Positive(message = "Payment amount must be positive")
    private BigDecimal paymentAmount;
}