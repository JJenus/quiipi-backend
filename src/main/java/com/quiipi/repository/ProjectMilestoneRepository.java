package com.quiipi.repository;

import com.quiipi.entity.ProjectMilestone;
import com.quiipi.entity.enums.MilestoneStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ProjectMilestoneRepository extends JpaRepository<ProjectMilestone, String> {
    
    List<ProjectMilestone> findByProjectId(String projectId);
    
    List<ProjectMilestone> findByProjectIdAndStatus(String projectId, MilestoneStatus status);
    
    List<ProjectMilestone> findByStatus(MilestoneStatus status);
}