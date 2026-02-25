package com.quiipi.dto;

import lombok.Data;

@Data
public class ProjectStatusCountDto {
    private long planning;
    private long inProgress;
    private long onHold;
    private long completed;
    private long cancelled;
}