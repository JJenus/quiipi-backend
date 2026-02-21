package com.quiipi.dto;

import com.quiipi.entity.enums.InvoiceStatus;
import lombok.Data;
import lombok.ToString;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Data
@ToString
public class InvoiceResponse {
    private String id;
    private String invoiceNumber;
    private ClientSummaryDto client;
    private ProjectSummaryDto project;
    private LocalDateTime issueDate;
    private LocalDateTime dueDate;
    private LocalDateTime paidDate;
    private List<InvoiceItemDto> items;
    private BigDecimal subtotal;
    private BigDecimal taxRate;
    private BigDecimal taxAmount;
    private BigDecimal discountAmount;
    private BigDecimal totalAmount;
    private BigDecimal amountPaid;
    private BigDecimal pendingBalance;
    private InvoiceStatus status;
    private List<PaymentSummaryDto> payments;
    
    public int getDaysOverdue() {
        if (dueDate == null || status == InvoiceStatus.PAID || status == InvoiceStatus.CANCELLED) {
            return 0;
        }
        if (dueDate.isBefore(LocalDateTime.now())) {
            return (int) ChronoUnit.DAYS.between(dueDate, LocalDateTime.now());
        }
        return 0;
    }
    
    public boolean isOverdue() {
        return getDaysOverdue() > 0;
    }
}
