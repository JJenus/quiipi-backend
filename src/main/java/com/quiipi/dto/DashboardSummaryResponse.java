package com.quiipi.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

@Data
public class DashboardSummaryResponse {
    // Financial Overview
    private BigDecimal totalOutstandingBalance;
    private BigDecimal overdueBalance;
    private BigDecimal monthlyRevenue;
    private BigDecimal yearlyRevenue;
    
    // Counts
    private int activeClientsCount;
    private int activeProjectsCount;
    private int pendingInvoicesCount;
    private int overdueInvoicesCount;
    
    // Expiring Items
    private List<ExpiringItemDto> expiringSubscriptions;
    private List<ExpiringItemDto> expiringDomains;
    private List<ExpiringItemDto> projectDeadlines;
    
    // Charts Data
    private List<ChartDataPoint> revenueByMonth;
    private List<ChartDataPoint> invoicesByStatus;
}
