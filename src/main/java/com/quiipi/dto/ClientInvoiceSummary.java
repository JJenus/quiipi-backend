package com.quiipi.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class ClientInvoiceSummary {
    private String clientId;
    private String clientName;
    private Integer totalInvoices;
    private BigDecimal totalInvoiced;
    private BigDecimal totalPaid;
    private BigDecimal totalPending;
    private Long draftCount;
    private Long sentCount;
    private Long partiallyPaidCount;
    private Long paidCount;
    private Long overdueCount;
    private Long cancelledCount;
}