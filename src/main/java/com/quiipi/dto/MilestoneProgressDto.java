package com.quiipi.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class MilestoneProgressDto {
    private long total;
    private long completed;
    private double percentage;
    private BigDecimal completedValue;
    private BigDecimal totalValue;
}