package com.quiipi.dto;

import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProjectTimelineDto {
    private String projectId;
    private String projectName;
    private LocalDateTime startDate;
    private LocalDateTime deadline;
    private LocalDateTime completedDate;
    
    private List<TimelineEventDto> events;
}