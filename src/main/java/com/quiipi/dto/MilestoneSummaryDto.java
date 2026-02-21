package com.quiipi.dto;

import com.quiipi.entity.enums.MilestoneStatus;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class MilestoneSummaryDto {
    private String id;
    private String name;
    private String description;
    private LocalDateTime dueDate;
    private MilestoneStatus status;
    private BigDecimal paymentAmount;
}
