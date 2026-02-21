package com.quiipi.dto;

import com.quiipi.entity.enums.InvoiceStatus;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class InvoiceSummaryDto {
    private String id;
    private String invoiceNumber;
    private LocalDateTime issueDate;
    private LocalDateTime dueDate;
    private BigDecimal totalAmount;
    private BigDecimal amountPaid;
    private BigDecimal pendingBalance;
    private InvoiceStatus status;
}
