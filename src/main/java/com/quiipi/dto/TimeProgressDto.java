package com.quiipi.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class TimeProgressDto {
    private LocalDateTime startDate;
    private LocalDateTime deadline;
    private long totalDays;
    private long elapsedDays;
    private long remainingDays;
    private double percentage;
    private boolean isOverdue;
}