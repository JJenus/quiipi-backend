package com.quiipi.entity;

import com.quiipi.entity.enums.ProjectPriority;
import com.quiipi.entity.enums.ProjectStatus;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
 
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "projects")
@Data
public class Project extends BaseTenantEntity {
    
    @Column(nullable = false)
    private String name;
    
    private String description;
    
    @ManyToOne
    @JoinColumn(name = "client_id")
    private Client client;
    
    @Column(name = "start_date")
    private LocalDateTime startDate;
    
    private LocalDateTime deadline;
    
    @Column(name = "completed_date")
    private LocalDateTime completedDate;
    
    @Enumerated(EnumType.STRING)
    private ProjectStatus status;
    
    @Enumerated(EnumType.STRING)
    private ProjectPriority priority;
    
    @Column(name = "estimated_budget", precision = 19, scale = 2)
    private BigDecimal estimatedBudget;
    
    @Column(name = "actual_cost", precision = 19, scale = 2)
    private BigDecimal actualCost;
    
    @Column(name = "hourly_rate", precision = 19, scale = 2)
    private BigDecimal hourlyRate;
    
    @Column(name = "repository_url")
    private String repositoryUrl;
    
    @Column(name = "staging_url")
    private String stagingUrl;
    
    @Column(name = "production_url")
    private String productionUrl;
    
    @OneToMany(mappedBy = "project", cascade = CascadeType.ALL)
    private List<Subscription> subscriptions;
    
    @OneToMany(mappedBy = "project")
    private List<Invoice> invoices;
    
    @OneToMany(mappedBy = "project", cascade = CascadeType.ALL)
    private List<ProjectMilestone> milestones;
}