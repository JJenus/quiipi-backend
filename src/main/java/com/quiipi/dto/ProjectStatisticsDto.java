package com.quiipi.dto;

import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProjectStatisticsDto {
    private long totalProjects;
    private long activeProjects;
    private long completedProjects;
    private long overdueProjects;
    private long upcomingDeadlines;
    
    private BigDecimal totalEstimatedBudget;
    private BigDecimal totalActualCost;
    private BigDecimal totalPendingBalance;
    
    private ProjectStatusCountDto statusCounts;
    private ProjectPriorityCountDto priorityCounts;
}