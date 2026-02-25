package com.quiipi.dto;

import lombok.Data;

@Data
public class ProjectPriorityCountDto {
    private long low;
    private long medium;
    private long high;
    private long critical;
}