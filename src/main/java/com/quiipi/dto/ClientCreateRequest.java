package com.quiipi.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class ClientCreateRequest {
    @NotBlank(message = "Company name is required")
    private String companyName;
    
    private String contactPerson;
    
    @Email(message = "Invalid email format")
    private String email;
    
    private String phone;
    
    private AddressDto billingAddress;
    
    private AddressDto shippingAddress;
    
    private String paymentTerms;
    
    private BigDecimal creditLimit;
    
    private String currency;
    
    private String notes;
}
