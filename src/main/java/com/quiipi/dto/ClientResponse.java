package com.quiipi.dto;

import com.quiipi.entity.enums.ClientStatus;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class ClientResponse {
    private String id;
    private String companyName;
    private String contactPerson;
    private String email;
    private String phone;
    private AddressDto billingAddress;
    private AddressDto shippingAddress;
    private String paymentTerms;
    private BigDecimal creditLimit;
    private String currency;
    private ClientStatus status;
    private String notes;
    private int projectCount;
    private BigDecimal totalPendingBalance;
    private List<ProjectSummaryDto> activeProjects;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
