package com.quiipi.entity;

import com.quiipi.entity.enums.InvoiceStatus;
import jakarta.persistence.*;
import lombok.Data;
import lombok.ToString;
import lombok.EqualsAndHashCode;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@ToString
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "invoices")
@Data
public class Invoice extends BaseTenantEntity {
    
    @Column(name = "invoice_number", unique = true)
    private String invoiceNumber;
    
    @ManyToOne
    @JoinColumn(name = "client_id")
    private Client client;
    
    @ManyToOne
    @JoinColumn(name = "project_id")
    private Project project;
    
    @Column(name = "issue_date")
    private LocalDateTime issueDate;
    
    @Column(name = "due_date")
    private LocalDateTime dueDate;
    
    @Column(name = "paid_date")
    private LocalDateTime paidDate;
    
    @OneToMany(mappedBy = "invoice", cascade = CascadeType.ALL)
    private List<InvoiceItem> items;
    
    @Column(precision = 19, scale = 2)
    private BigDecimal subtotal;
    
    @Column(name = "tax_rate", precision = 19, scale = 2)
    private BigDecimal taxRate;
    
    @Column(name = "tax_amount", precision = 19, scale = 2)
    private BigDecimal taxAmount;
    
    @Column(name = "discount_amount", precision = 19, scale = 2)
    private BigDecimal discountAmount;
    
    @Column(name = "total_amount", precision = 19, scale = 2)
    private BigDecimal totalAmount;
    
    @Column(name = "amount_paid", precision = 19, scale = 2)
    private BigDecimal amountPaid;
    
    @Column(name = "pending_balance", precision = 19, scale = 2)
    private BigDecimal pendingBalance;
    
    @Enumerated(EnumType.STRING)
    private InvoiceStatus status;
    
    @Column(name = "payment_method")
    private String paymentMethod;
    
    @Column(name = "transaction_id")
    private String transactionId;
    
    private String notes;
    
    private String termsAndConditions;
    
    @OneToMany(mappedBy = "invoice", cascade = CascadeType.ALL)
    private List<Payment> payments;
    
    public int getDaysOverdue() {
        if (dueDate == null || status == InvoiceStatus.PAID || status == InvoiceStatus.CANCELLED) {
            return 0;
        }
        if (dueDate.isBefore(java.time.LocalDateTime.now())) {
            return (int) java.time.temporal.ChronoUnit.DAYS.between(dueDate, java.time.LocalDateTime.now());
        }
        return 0;
    }
}