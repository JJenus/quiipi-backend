package com.quiipi.dto;

import com.quiipi.entity.enums.ProjectStatus;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class ProjectSummaryDto {
    private String id;
    private String name;
    private String description;
    private ClientSummaryDto client;
    private LocalDateTime deadline;
    private ProjectStatus status;
    private BigDecimal pendingBalance;
}
