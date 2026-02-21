package com.quiipi.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

@Data
public class ClientFinancialSummary {
    private BigDecimal totalInvoiced;
    private BigDecimal totalPaid;
    private BigDecimal pendingBalance;
    private List<InvoiceSummaryDto> recentInvoices;
    private List<PaymentSummaryDto> recentPayments;
}
