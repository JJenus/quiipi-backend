package com.quiipi.dto;

import com.quiipi.entity.enums.ClientStatus;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class ClientUpdateRequest {
    private String companyName;
    private String contactPerson;
    private String email;
    private String phone;
    private AddressDto billingAddress;
    private AddressDto shippingAddress;
    private String paymentTerms;
    private BigDecimal creditLimit;
    private ClientStatus status;
    private String notes;
}
