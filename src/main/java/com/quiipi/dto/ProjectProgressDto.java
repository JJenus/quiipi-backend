package com.quiipi.dto;

import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProjectProgressDto {
    private String projectId;
    private String projectName;
    private double overallProgress; // 0-100
    
    private MilestoneProgressDto milestoneProgress;
    private TimeProgressDto timeProgress;
    private BudgetProgressDto budgetProgress;
}