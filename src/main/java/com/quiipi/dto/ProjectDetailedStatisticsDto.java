package com.quiipi.dto;

import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProjectDetailedStatisticsDto {
    private String projectId;
    private String projectName;
    private String status;
    private String priority;
    
    private long totalMilestones;
    private long completedMilestones;
    private long pendingMilestones;
    private double milestoneCompletionPercentage;
    
    private BigDecimal totalMilestoneValue;
    private BigDecimal invoicedAmount;
    private BigDecimal paidAmount;
    private BigDecimal pendingAmount;
    
    private long totalInvoices;
    private long totalSubscriptions;
    
    private LocalDateTime startDate;
    private LocalDateTime deadline;
    private LocalDateTime completedDate;
    private long daysRemaining;
    private boolean isOverdue;
    
    private List<MilestoneSummaryDto> upcomingMilestones;
}