package com.quiipi.repository;

import com.quiipi.entity.Project;
import com.quiipi.entity.enums.ProjectStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ProjectRepository extends JpaRepository<Project, String> {
    
    List<Project> findByUserId(String userId);
    
    List<Project> findByUserIdAndClientId(String userId, String clientId);
    
    List<Project> findByUserIdAndStatus(String userId, ProjectStatus status);
    
    @Query("SELECT p FROM Project p WHERE p.userId = :userId AND p.deadline BETWEEN :start AND :end AND p.status != :excludedStatus")
    List<Project> findByDeadlineBetweenAndStatusNot(
            @Param("userId") String userId,
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end,
            @Param("excludedStatus") ProjectStatus excludedStatus);
    
    @Query("SELECT p FROM Project p WHERE p.userId = :userId AND " +
           "(LOWER(p.name) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(p.description) LIKE LOWER(CONCAT('%', :search, '%')))")
    List<Project> searchProjects(@Param("userId") String userId, @Param("search") String search);
    
    @Query("SELECT p FROM Project p WHERE p.userId = :userId AND p.deadline < :date AND p.status NOT IN :excludedStatuses")
    List<Project> findOverdueProjects(@Param("userId") String userId,
                                      @Param("date") LocalDateTime date, 
                                      @Param("excludedStatuses") List<ProjectStatus> excludedStatuses);
}