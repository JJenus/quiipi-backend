package com.quiipi.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class BudgetProgressDto {
    private BigDecimal estimated;
    private BigDecimal actual;
    private BigDecimal remaining;
    private double percentage;
    private double variance;
}