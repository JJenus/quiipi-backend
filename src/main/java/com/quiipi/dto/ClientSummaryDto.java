package com.quiipi.dto;

import com.quiipi.entity.enums.ClientStatus;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class ClientSummaryDto {
    private String id;
    private String companyName;
    private String contactPerson;
    private String email;
    private ClientStatus status;
    private BigDecimal pendingBalance;
    private int activeProjectsCount;
    private int overdueInvoicesCount;
}
