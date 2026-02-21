package com.quiipi.dto;

import com.quiipi.entity.enums.PaymentMethod;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class InvoicePaymentRequest {
    @NotNull(message = "Invoice ID is required")
    private String invoiceId;
    
    @NotNull(message = "Amount is required")
    private BigDecimal amount;
    
    private LocalDateTime paymentDate;
    
    private PaymentMethod paymentMethod;
    
    private String referenceNumber;
    
    private String notes;
}
