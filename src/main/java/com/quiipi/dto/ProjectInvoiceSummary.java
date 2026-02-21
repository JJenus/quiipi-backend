package com.quiipi.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class ProjectInvoiceSummary {
    private String projectId;
    private String projectName;
    private int totalInvoices;
    private BigDecimal totalInvoiced;
    private BigDecimal totalPaid;
    private BigDecimal totalPending;
    
    // Counts by status
    private long draftCount;
    private long sentCount;
    private long partiallyPaidCount;
    private long paidCount;
    private long overdueCount;
    private long cancelledCount;
}