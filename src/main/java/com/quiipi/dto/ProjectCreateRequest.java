package com.quiipi.dto;

import com.quiipi.entity.enums.ProjectPriority;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class ProjectCreateRequest {
    @NotBlank(message = "Project name is required")
    private String name;
    
    private String description;
    
    @NotBlank(message = "Client ID is required")
    private String clientId;
    
    private LocalDateTime startDate;
    
    private LocalDateTime deadline;
    
    private ProjectPriority priority;
    
    private BigDecimal estimatedBudget;
    
    private BigDecimal hourlyRate;
    
    private String repositoryUrl;
    
    private String stagingUrl;
    
    private String productionUrl;
}
