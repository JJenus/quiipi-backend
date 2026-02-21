package com.quiipi.mapper;

import com.quiipi.dto.*;
import com.quiipi.entity.Invoice;
import com.quiipi.entity.InvoiceItem;
import com.quiipi.entity.Payment;
import org.mapstruct.*;

import java.util.List;
 
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE,
        uses = {ClientMapper.class, ProjectMapper.class})
public interface InvoiceMapper {
    
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "client", ignore = true)
    @Mapping(target = "project", ignore = true)
    @Mapping(target = "invoiceNumber", ignore = true)
    @Mapping(target = "items", ignore = true)
    @Mapping(target = "subtotal", ignore = true)
    @Mapping(target = "taxAmount", ignore = true)
    @Mapping(target = "totalAmount", ignore = true)
    @Mapping(target = "amountPaid", ignore = true)
    @Mapping(target = "pendingBalance", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "paidDate", ignore = true)
    @Mapping(target = "payments", ignore = true)
    @Mapping(target = "userId", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Invoice toEntity(InvoiceCreateRequest request);
    
    @Mapping(target = "daysOverdue", ignore = true)
    @Mapping(target = "overdue", ignore = true)
    @Mapping(target = "payments", source = "payments")
    @Mapping(target = "items", source = "items")  // ADD THIS LINE to map items
    InvoiceResponse toResponse(Invoice invoice);
    
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "invoice", ignore = true)
    @Mapping(target = "userId", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    InvoiceItem toEntity(InvoiceItemRequest request);
    
    InvoiceItemDto toDto(InvoiceItem item);
    
    void updateEntity(InvoiceCreateRequest request, @MappingTarget Invoice invoice);
    
    List<InvoiceItem> toEntityList(List<InvoiceItemRequest> requests);
    
    List<InvoiceItemDto> toDtoList(List<InvoiceItem> items);
    
    @Mapping(target = "id", source = "payment.id")
    @Mapping(target = "amount", source = "payment.amount")
    @Mapping(target = "paymentDate", source = "payment.paymentDate")
    @Mapping(target = "paymentMethod", source = "payment.paymentMethod")
    @Mapping(target = "referenceNumber", source = "payment.referenceNumber")
    PaymentSummaryDto toPaymentSummary(Payment payment);
}