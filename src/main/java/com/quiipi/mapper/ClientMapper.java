package com.quiipi.mapper;

import com.quiipi.dto.AddressDto;
import com.quiipi.dto.ClientCreateRequest;
import com.quiipi.dto.ClientResponse;
import com.quiipi.dto.ClientSummaryDto;
import com.quiipi.dto.ClientUpdateRequest;
import com.quiipi.dto.InvoiceSummaryDto;
import com.quiipi.dto.ProjectSummaryDto;
import com.quiipi.entity.Address;
import com.quiipi.entity.Client;
import com.quiipi.entity.Invoice;
import com.quiipi.entity.Project;
import org.mapstruct.*;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ClientMapper {
    
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "projects", ignore = true)
    @Mapping(target = "invoices", ignore = true)
    @Mapping(target = "subscriptions", ignore = true)
    @Mapping(target = "userId", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "status", constant = "ACTIVE")
    Client toEntity(ClientCreateRequest request);
    
    @Mapping(target = "billingAddress", source = "billingAddress")
    @Mapping(target = "shippingAddress", source = "shippingAddress")
    ClientResponse toResponse(Client client);
    
    ClientSummaryDto toSummaryDto(Client client);
    
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "projects", ignore = true)
    @Mapping(target = "invoices", ignore = true)
    @Mapping(target = "subscriptions", ignore = true)
    @Mapping(target = "userId", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateEntity(ClientUpdateRequest request, @MappingTarget Client client);
    
    AddressDto toAddressDto(Address address);
    
    Address toAddress(AddressDto addressDto);
    
    @Mapping(target = "pendingBalance", ignore = true)
    ProjectSummaryDto toProjectSummary(Project project);
    
    // Missing method that ClientService is calling
    @Mapping(target = "id", source = "invoice.id")
    @Mapping(target = "invoiceNumber", source = "invoice.invoiceNumber")
    @Mapping(target = "issueDate", source = "invoice.issueDate")
    @Mapping(target = "dueDate", source = "invoice.dueDate")
    @Mapping(target = "totalAmount", source = "invoice.totalAmount")
    @Mapping(target = "amountPaid", source = "invoice.amountPaid")
    @Mapping(target = "pendingBalance", source = "invoice.pendingBalance")
    @Mapping(target = "status", source = "invoice.status")
    InvoiceSummaryDto toInvoiceSummary(Invoice invoice);
}