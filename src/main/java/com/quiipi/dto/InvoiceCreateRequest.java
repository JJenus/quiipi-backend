package com.quiipi.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class InvoiceCreateRequest {
    @NotBlank(message = "Client ID is required")
    private String clientId;
    
    private String projectId;
    
    private LocalDateTime issueDate;
    
    private LocalDateTime dueDate;
    
    private List<InvoiceItemRequest> items;
    
    private BigDecimal taxRate;
    
    private BigDecimal discountAmount;
    
    private String notes;
    
    private String termsAndConditions;
}
