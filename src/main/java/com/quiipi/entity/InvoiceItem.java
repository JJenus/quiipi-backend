package com.quiipi.entity;

import jakarta.persistence.*;  
import lombok.Data;
import lombok.ToString;
import lombok.EqualsAndHashCode;
import java.math.BigDecimal;

@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "invoice_items")
@Data
@ToString
public class InvoiceItem extends BaseTenantEntity {
    
    @ManyToOne
    @JoinColumn(name = "invoice_id")
    private Invoice invoice;
    
    private String description;
    
    @Column(name = "item_type")
    private String itemType;
    
    private Integer quantity;
    
    @Column(name = "unit_price", precision = 19, scale = 2)
    private BigDecimal unitPrice;
    
    @Column(name = "discount_percentage", precision = 19, scale = 2)
    private BigDecimal discountPercentage;
    
    @Column(precision = 19, scale = 2)
    private BigDecimal amount;
    
    private String notes;
}