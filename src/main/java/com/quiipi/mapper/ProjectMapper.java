package com.quiipi.mapper;

import com.quiipi.dto.*;
import com.quiipi.entity.Project;
import com.quiipi.entity.ProjectMilestone;
import com.quiipi.entity.Subscription;
import com.quiipi.entity.Invoice;
import org.mapstruct.*;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE, 
        uses = {ClientMapper.class})
public interface ProjectMapper {
    
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "client", ignore = true)
    @Mapping(target = "subscriptions", ignore = true)
    @Mapping(target = "invoices", ignore = true)
    @Mapping(target = "milestones", ignore = true)
    @Mapping(target = "actualCost", ignore = true)
    @Mapping(target = "completedDate", ignore = true)
    @Mapping(target = "userId", ignore = true)
    
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "status", ignore = true)
    Project toEntity(ProjectCreateRequest request);
    
    @Mapping(target = "pendingBalance", ignore = true)
    @Mapping(target = "subscriptions", ignore = true)
    @Mapping(target = "invoices", ignore = true)
    @Mapping(target = "milestones", ignore = true)
    @Mapping(target = "client", source = "client")
    ProjectResponse toResponse(Project project);
    
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "client", ignore = true)
    @Mapping(target = "subscriptions", ignore = true)
    @Mapping(target = "invoices", ignore = true)
    @Mapping(target = "milestones", ignore = true)
    @Mapping(target = "userId", ignore = true)
    
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateEntity(ProjectCreateRequest request, @MappingTarget Project project);
    
    @Mapping(target = "id", source = "subscription.id")
    @Mapping(target = "name", source = "subscription.name")
    @Mapping(target = "type", source = "subscription.type")
    @Mapping(target = "provider", source = "subscription.provider")
    @Mapping(target = "cost", source = "subscription.cost")
    @Mapping(target = "currency", source = "subscription.currency")
    @Mapping(target = "expiryDate", source = "subscription.expiryDate")
    @Mapping(target = "status", source = "subscription.status")
    SubscriptionSummaryDto toSubscriptionSummary(Subscription subscription);
    
    @Mapping(target = "id", source = "invoice.id")
    @Mapping(target = "invoiceNumber", source = "invoice.invoiceNumber")
    @Mapping(target = "issueDate", source = "invoice.issueDate")
    @Mapping(target = "dueDate", source = "invoice.dueDate")
    @Mapping(target = "totalAmount", source = "invoice.totalAmount")
    @Mapping(target = "amountPaid", source = "invoice.amountPaid")
    @Mapping(target = "pendingBalance", source = "invoice.pendingBalance")
    @Mapping(target = "status", source = "invoice.status")
    InvoiceSummaryDto toInvoiceSummary(Invoice invoice);
    
    @Mapping(target = "id", source = "milestone.id")
    @Mapping(target = "name", source = "milestone.name")
    @Mapping(target = "description", source = "milestone.description")
    @Mapping(target = "dueDate", source = "milestone.dueDate")
    @Mapping(target = "status", source = "milestone.status")
    @Mapping(target = "paymentAmount", source = "milestone.paymentAmount")
    MilestoneSummaryDto toMilestoneSummary(ProjectMilestone milestone);
} 