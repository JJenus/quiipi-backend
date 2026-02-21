package com.quiipi.entity;

import com.quiipi.entity.enums.ClientStatus;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.math.BigDecimal;
import java.util.List;

@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "clients")
@Data
public class Client extends BaseTenantEntity {
    
    @Column(name = "company_name", nullable = false)
    private String companyName;
    
    @Column(name = "contact_person")
    private String contactPerson;
    
    private String email;
    
    private String phone;
    
    @Column(name = "alternate_phone")
    private String alternatePhone;
    
    private String website;
    
    @Column(name = "tax_id")
    private String taxId;
    
    @Embedded
    @AttributeOverrides({
        @AttributeOverride(name = "street", column = @Column(name = "billing_street")),
        @AttributeOverride(name = "city", column = @Column(name = "billing_city")),
        @AttributeOverride(name = "state", column = @Column(name = "billing_state")),
        @AttributeOverride(name = "postalCode", column = @Column(name = "billing_postal_code")),
        @AttributeOverride(name = "country", column = @Column(name = "billing_country"))
    })
    private Address billingAddress;
    
    @Embedded
    @AttributeOverrides({
        @AttributeOverride(name = "street", column = @Column(name = "shipping_street")),
        @AttributeOverride(name = "city", column = @Column(name = "shipping_city")),
        @AttributeOverride(name = "state", column = @Column(name = "shipping_state")),
        @AttributeOverride(name = "postalCode", column = @Column(name = "shipping_postal_code")),
        @AttributeOverride(name = "country", column = @Column(name = "shipping_country"))
    })
    private Address shippingAddress;
    
    @Column(name = "payment_terms")
    private String paymentTerms;
    
    @Column(name = "credit_limit", precision = 19, scale = 2)
    private BigDecimal creditLimit;
    
    private String currency;
    
    @Enumerated(EnumType.STRING) 
    private ClientStatus status;
    
    private String notes;
    
    @OneToMany(mappedBy = "client", cascade = CascadeType.ALL)
    private List<Project> projects;
    
    @OneToMany(mappedBy = "client")
    private List<Invoice> invoices;
    
    @OneToMany(mappedBy = "client")
    private List<Subscription> subscriptions;
}