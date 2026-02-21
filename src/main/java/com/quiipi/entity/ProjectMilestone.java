package com.quiipi.entity;

import com.quiipi.entity.enums.MilestoneStatus;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.math.BigDecimal;
import java.time.LocalDateTime; 

@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "project_milestones")
@Data
public class ProjectMilestone extends BaseTenantEntity {
    
    @ManyToOne
    @JoinColumn(name = "project_id")
    private Project project;
    
    @Column(nullable = false)
    private String name;
    
    private String description;
    
    @Column(name = "due_date")
    private LocalDateTime dueDate;
    
    @Column(name = "completed_date")
    private LocalDateTime completedDate;
    
    @Enumerated(EnumType.STRING)
    private MilestoneStatus status;
    
    @Column(name = "payment_amount", precision = 19, scale = 2)
    private BigDecimal paymentAmount;
    
    @Column(name = "invoice_generated")
    private boolean invoiceGenerated;
    
    @Column(name = "invoice_id")
    private String invoiceId;
}