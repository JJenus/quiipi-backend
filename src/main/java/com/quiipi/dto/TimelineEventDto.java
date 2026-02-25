package com.quiipi.dto;

import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDateTime;
import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TimelineEventDto {
    private String id;
    private String title;
    private String description;
    private LocalDateTime date;
    private String type; // MILESTONE, INVOICE, SUBSCRIPTION, PROJECT_START, PROJECT_END, DEADLINE
    private String status;
    private BigDecimal amount;
}