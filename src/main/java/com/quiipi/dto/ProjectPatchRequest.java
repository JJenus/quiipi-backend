package com.quiipi.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ProjectPatchRequest {
    private String name;
    private String description;
    private String clientId;
    private LocalDateTime startDate;
    private LocalDateTime deadline;
    private String status;
    private String priority;
    private BigDecimal estimatedBudget;
    private BigDecimal hourlyRate;
    private String repositoryUrl;
    private String stagingUrl;
    private String productionUrl;
}

