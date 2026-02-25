package com.quiipi.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class MilestonePatchRequest {
    private String name;
    private String description;
    private LocalDateTime dueDate;
    private String status;
    private BigDecimal paymentAmount;
}