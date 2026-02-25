package com.quiipi.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class MilestoneCreateRequest {
    @NotBlank(message = "Milestone name is required")
    private String name;
    
    private String description;
    
    @NotNull(message = "Due date is required")
    private LocalDateTime dueDate;
    
    @Positive(message = "Payment amount must be positive")
    private BigDecimal paymentAmount;
}