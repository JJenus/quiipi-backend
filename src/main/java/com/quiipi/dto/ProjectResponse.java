package com.quiipi.dto;

import com.quiipi.entity.enums.ProjectPriority;
import com.quiipi.entity.enums.ProjectStatus;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Data
public class ProjectResponse {
    private String id;
    private String name;
    private String description;
    private ClientSummaryDto client;
    private LocalDateTime startDate;
    private LocalDateTime deadline;
    private ProjectStatus status;
    private ProjectPriority priority;
    private BigDecimal estimatedBudget;
    private BigDecimal actualCost;
    private BigDecimal hourlyRate;
    private BigDecimal pendingBalance;
    private String repositoryUrl;
    private String stagingUrl;
    private String productionUrl;
    private List<SubscriptionSummaryDto> subscriptions;
    private List<InvoiceSummaryDto> invoices;
    private List<MilestoneSummaryDto> milestones;
    
    public int getDaysUntilDeadline() {
        if (deadline == null) return 0;
        return (int) ChronoUnit.DAYS.between(LocalDateTime.now(), deadline);
    }
    
    public boolean isDeadlineNear() {
        int days = getDaysUntilDeadline();
        return days > 0 && days <= 7;
    }
}
