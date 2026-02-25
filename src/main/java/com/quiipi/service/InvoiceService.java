package com.quiipi.service;

import com.quiipi.dto.*;
import com.quiipi.entity.*;
import com.quiipi.entity.enums.InvoiceStatus;
import com.quiipi.exception.ResourceNotFoundException;
import com.quiipi.exception.UnauthorizedException;
import com.quiipi.mapper.InvoiceMapper;
import com.quiipi.repository.*;
import com.quiipi.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class InvoiceService {
    
    private final InvoiceRepository invoiceRepository;
    private final ClientRepository clientRepository;
    private final ProjectRepository projectRepository;
    private final PaymentRepository paymentRepository;
    private final InvoiceMapper invoiceMapper;
    private final NotificationService notificationService;
    
    @Transactional
    public InvoiceResponse createInvoice(InvoiceCreateRequest request) {
        String userId = SecurityUtils.getCurrentUserId();
        log.info("Creating new invoice for client: {}", request.getClientId());
        
        Client client = clientRepository.findById(request.getClientId())
                .orElseThrow(() -> new ResourceNotFoundException("Client not found with id: " + request.getClientId()));
        
        // Verify client ownership
        if (!client.getUserId().equals(userId)) {
            throw new UnauthorizedException("You don't have permission to access this client");
        }
        
        Invoice invoice = invoiceMapper.toEntity(request);
        invoice.setClient(client);
        
        if (request.getProjectId() != null && !request.getProjectId().isEmpty()) {
            Project project = projectRepository.findById(request.getProjectId())
                    .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + request.getProjectId()));
            
            // Verify project ownership
            if (!project.getUserId().equals(userId)) {
                throw new UnauthorizedException("You don't have permission to access this project");
            }
            
            invoice.setProject(project);
        }
        
        // Set invoice number
        invoice.setInvoiceNumber(generateInvoiceNumber());
        
        // Set dates
        invoice.setIssueDate(request.getIssueDate() != null ? request.getIssueDate() : LocalDateTime.now());
        invoice.setDueDate(request.getDueDate() != null ? request.getDueDate() : LocalDateTime.now().plusDays(30));
        
        // CRITICAL FIX: Create and set invoice items from request
        if (request.getItems() != null && !request.getItems().isEmpty()) {
            log.debug("Creating {} invoice items", request.getItems().size());
            
            List<InvoiceItem> items = request.getItems().stream()
                    .map(itemRequest -> {
                        InvoiceItem item = invoiceMapper.toEntity(itemRequest);
                        item.setInvoice(invoice);  // Set bidirectional relationship
                        item.setUserId(userId);
                        return item;
                    })
                    .collect(Collectors.toList());
            
            invoice.setItems(items);
            log.debug("Set {} items on invoice", items.size());
        } else {
            invoice.setItems(List.of()); // Empty list instead of null
            log.debug("No items in request");
        }
        
        // Calculate amounts (this will use the items we just set)
        calculateInvoiceAmounts(invoice);
        
        invoice.setAmountPaid(BigDecimal.ZERO);
        invoice.setPendingBalance(invoice.getTotalAmount());
        invoice.setStatus(InvoiceStatus.DRAFT);
        invoice.setUserId(userId);
        
        Invoice savedInvoice = invoiceRepository.save(invoice);
        log.debug("Saved invoice with id: {}, items count: {}", 
                  savedInvoice.getId(), 
                  savedInvoice.getItems() != null ? savedInvoice.getItems().size() : 0);
        
        return getInvoiceResponse(savedInvoice);
    }
    
    @Transactional(readOnly = true)
    public InvoiceResponse getInvoice(String id) {
        String userId = SecurityUtils.getCurrentUserId();
        Invoice invoice = findInvoiceByIdAndUser(id, userId);
        return getInvoiceResponse(invoice);
    }
    
    @Transactional(readOnly = true)
    public List<InvoiceResponse> getAllInvoices(String status, String clientId) {
        String userId = SecurityUtils.getCurrentUserId();
        List<Invoice> invoices;
        
        if (clientId != null && !clientId.isEmpty()) {
            // Verify client ownership
            Client client = clientRepository.findById(clientId)
                    .orElseThrow(() -> new ResourceNotFoundException("Client not found with id: " + clientId));
            
            if (!client.getUserId().equals(userId)) {
                throw new UnauthorizedException("You don't have permission to access this client");
            }
            
            invoices = invoiceRepository.findByUserIdAndClientId(userId, clientId);
        } else if (status != null && !status.isEmpty()) {
            invoices = invoiceRepository.findByUserIdAndStatus(userId, InvoiceStatus.valueOf(status));
        } else {
            invoices = invoiceRepository.findByUserId(userId);
        }
        
        return invoices.stream()
                .map(this::getInvoiceResponse)
                .collect(Collectors.toList());
    }
    
    @Transactional
    public InvoiceResponse updateInvoice(String id, InvoiceCreateRequest request) {
        String userId = SecurityUtils.getCurrentUserId();
        log.info("Updating invoice with id: {}", id);
        
        Invoice invoice = findInvoiceByIdAndUser(id, userId);
        invoiceMapper.updateEntity(request, invoice);
        
        // Recalculate amounts
        calculateInvoiceAmounts(invoice);
        invoice.setPendingBalance(invoice.getTotalAmount().subtract(invoice.getAmountPaid()));
        
        Invoice updatedInvoice = invoiceRepository.save(invoice);
        
        return getInvoiceResponse(updatedInvoice);
    }
    
    @Transactional
    public void deleteInvoice(String id) {
        String userId = SecurityUtils.getCurrentUserId();
        log.info("Deleting invoice with id: {}", id);
        
        Invoice invoice = findInvoiceByIdAndUser(id, userId);
        invoiceRepository.delete(invoice);
    }
    
    @Transactional
    public InvoiceResponse addPayment(String invoiceId, InvoicePaymentRequest request) {
        String userId = SecurityUtils.getCurrentUserId();
        log.info("Adding payment to invoice: {}", invoiceId);
        
        Invoice invoice = findInvoiceByIdAndUser(invoiceId, userId);
        
        Payment payment = new Payment();
        payment.setInvoice(invoice);
        payment.setAmount(request.getAmount());
        payment.setPaymentDate(request.getPaymentDate() != null ? request.getPaymentDate() : LocalDateTime.now());
        payment.setPaymentMethod(request.getPaymentMethod());
        payment.setReferenceNumber(request.getReferenceNumber());
        payment.setNotes(request.getNotes());
        payment.setUserId(userId);
        
        payment = paymentRepository.save(payment);
        
        // Update invoice payment info
        BigDecimal newAmountPaid = invoice.getAmountPaid().add(request.getAmount());
        invoice.setAmountPaid(newAmountPaid);
        
        BigDecimal newPendingBalance = invoice.getTotalAmount().subtract(newAmountPaid);
        invoice.setPendingBalance(newPendingBalance);
        
        // Update status based on payment
        if (newPendingBalance.compareTo(BigDecimal.ZERO) == 0) {
            invoice.setStatus(InvoiceStatus.PAID);
            invoice.setPaidDate(LocalDateTime.now());
        } else if (newAmountPaid.compareTo(BigDecimal.ZERO) > 0) {
            invoice.setStatus(InvoiceStatus.PARTIALLY_PAID);
        }
        
        Invoice updatedInvoice = invoiceRepository.save(invoice);
        
        return getInvoiceResponse(updatedInvoice);
    }
    
    @Transactional(readOnly = true)
    public List<InvoiceResponse> getOverdueInvoices() {
        String userId = SecurityUtils.getCurrentUserId();
        LocalDateTime now = LocalDateTime.now();
        List<Invoice> invoices = invoiceRepository.findByDueDateBeforeAndStatusIn(
                userId, now, List.of(InvoiceStatus.SENT, InvoiceStatus.PARTIALLY_PAID));
        
        return invoices.stream()
                .map(this::getInvoiceResponse)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public List<InvoiceResponse> getPendingInvoices() {
        String userId = SecurityUtils.getCurrentUserId();
        List<Invoice> invoices = invoiceRepository.findByStatusIn(
                userId, List.of(InvoiceStatus.SENT, InvoiceStatus.PARTIALLY_PAID, InvoiceStatus.OVERDUE));
        
        return invoices.stream()
                .map(this::getInvoiceResponse)
                .collect(Collectors.toList());
    }
    
    @Transactional
    public String generateInvoiceNumber() {
        String year = DateTimeFormatter.ofPattern("yyyy").format(LocalDateTime.now());
        String randomPart = UUID.randomUUID().toString().substring(0, 4).toUpperCase();
        String invoiceNumber = "INV-" + year + "-" + randomPart;
        
        // Ensure uniqueness
        while (invoiceRepository.existsByInvoiceNumber(invoiceNumber)) {
            randomPart = UUID.randomUUID().toString().substring(0, 4).toUpperCase();
            invoiceNumber = "INV-" + year + "-" + randomPart;
        }
        
        return invoiceNumber;
    }
    
    @Transactional
    public void sendInvoice(String id) {
        String userId = SecurityUtils.getCurrentUserId();
        Invoice invoice = findInvoiceByIdAndUser(id, userId);
        invoice.setStatus(InvoiceStatus.SENT);
        invoiceRepository.save(invoice);
        
        // TODO: Send email to client
        log.info("Invoice {} sent to client", invoice.getInvoiceNumber());
    }
    
    private Invoice findInvoiceByIdAndUser(String id, String userId) {
        Invoice invoice = invoiceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Invoice not found with id: " + id));
        
        // Verify ownership
        if (!invoice.getUserId().equals(userId)) {
            throw new UnauthorizedException("You don't have permission to access this invoice");
        }
        
        return invoice;
    }
    
    /**
     * Get all invoices for a specific project
     */
    @Transactional(readOnly = true)
    public List<InvoiceResponse> getInvoicesByProject(String projectId) {
        String userId = SecurityUtils.getCurrentUserId();
        log.info("Getting invoices for project: {}", projectId);
        
        // Verify project ownership
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + projectId));
        
        if (!project.getUserId().equals(userId)) {
            throw new UnauthorizedException("You don't have permission to access this project");
        }
        
        List<Invoice> invoices = invoiceRepository.findByUserIdAndProjectId(userId, projectId);
        
        log.debug("Found {} invoices for project: {}", invoices.size(), projectId);
        
        return invoices.stream()
                .map(this::getInvoiceResponse)
                .collect(Collectors.toList());
    }
    
    /**
     * Get invoices for a project with status filter
     */
    @Transactional(readOnly = true)
    public List<InvoiceResponse> getInvoicesByProjectAndStatus(String projectId, InvoiceStatus status) {
        String userId = SecurityUtils.getCurrentUserId();
        log.info("Getting invoices for project: {} with status: {}", projectId, status);
        
        // Verify project ownership
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + projectId));
        
        if (!project.getUserId().equals(userId)) {
            throw new UnauthorizedException("You don't have permission to access this project");
        }
        
        List<Invoice> invoices = invoiceRepository.findByUserIdAndProjectId(userId, projectId)
                .stream()
                .filter(invoice -> status == null || invoice.getStatus() == status)
                .collect(Collectors.toList());
        
        return invoices.stream()
                .map(this::getInvoiceResponse)
                .collect(Collectors.toList());
    }
    
    /**
     * Get invoice summary for a project (counts and totals)
     */
    @Transactional(readOnly = true)
    public ProjectInvoiceSummary getProjectInvoiceSummary(String projectId) {
        String userId = SecurityUtils.getCurrentUserId();
        log.info("Getting invoice summary for project: {}", projectId);
        
        // Verify project ownership
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + projectId));
        
        if (!project.getUserId().equals(userId)) {
            throw new UnauthorizedException("You don't have permission to access this project");
        }
        
        List<Invoice> invoices = invoiceRepository.findByUserIdAndProjectId(userId, projectId);
        
        ProjectInvoiceSummary summary = new ProjectInvoiceSummary();
        summary.setProjectId(projectId);
        summary.setProjectName(project.getName());
        summary.setTotalInvoices(invoices.size());
        
        // Calculate totals by status
        BigDecimal totalInvoiced = BigDecimal.ZERO;
        BigDecimal totalPaid = BigDecimal.ZERO;
        BigDecimal totalPending = BigDecimal.ZERO;
        
        for (Invoice invoice : invoices) {
            totalInvoiced = totalInvoiced.add(invoice.getTotalAmount() != null ? invoice.getTotalAmount() : BigDecimal.ZERO);
            totalPaid = totalPaid.add(invoice.getAmountPaid() != null ? invoice.getAmountPaid() : BigDecimal.ZERO);
            totalPending = totalPending.add(invoice.getPendingBalance() != null ? invoice.getPendingBalance() : BigDecimal.ZERO);
        }
        
        summary.setTotalInvoiced(totalInvoiced);
        summary.setTotalPaid(totalPaid);
        summary.setTotalPending(totalPending);
        
        // Count by status
        summary.setDraftCount(countByStatus(invoices, InvoiceStatus.DRAFT));
        summary.setSentCount(countByStatus(invoices, InvoiceStatus.SENT));
        summary.setPartiallyPaidCount(countByStatus(invoices, InvoiceStatus.PARTIALLY_PAID));
        summary.setPaidCount(countByStatus(invoices, InvoiceStatus.PAID));
        summary.setOverdueCount(countByStatus(invoices, InvoiceStatus.OVERDUE));
        summary.setCancelledCount(countByStatus(invoices, InvoiceStatus.CANCELLED));
        
        return summary;
    }
    
    /**
     * Get invoice summary for a specific client
     */
    @Transactional(readOnly = true)
    public ClientInvoiceSummary getClientInvoiceSummary(String clientId) {
        String userId = SecurityUtils.getCurrentUserId();
        log.info("Getting invoice summary for client: {}", clientId);
        
        // Verify client ownership
        Client client = clientRepository.findById(clientId)
                .orElseThrow(() -> new ResourceNotFoundException("Client not found with id: " + clientId));
        
        if (!client.getUserId().equals(userId)) {
            throw new UnauthorizedException("You don't have permission to access this client");
        }
        
        List<Invoice> invoices = invoiceRepository.findByUserIdAndClientId(userId, clientId);
        
        ClientInvoiceSummary summary = new ClientInvoiceSummary();
        summary.setClientId(clientId);
        summary.setClientName(client.getCompanyName());
        summary.setTotalInvoices(invoices.size());
        
        // Calculate totals
        BigDecimal totalInvoiced = BigDecimal.ZERO;
        BigDecimal totalPaid = BigDecimal.ZERO;
        BigDecimal totalPending = BigDecimal.ZERO;
        
        for (Invoice invoice : invoices) {
            totalInvoiced = totalInvoiced.add(invoice.getTotalAmount() != null ? invoice.getTotalAmount() : BigDecimal.ZERO);
            totalPaid = totalPaid.add(invoice.getAmountPaid() != null ? invoice.getAmountPaid() : BigDecimal.ZERO);
            totalPending = totalPending.add(invoice.getPendingBalance() != null ? invoice.getPendingBalance() : BigDecimal.ZERO);
        }
        
        summary.setTotalInvoiced(totalInvoiced);
        summary.setTotalPaid(totalPaid);
        summary.setTotalPending(totalPending);
        
        // Count by status
        summary.setDraftCount(countByStatus(invoices, InvoiceStatus.DRAFT));
        summary.setSentCount(countByStatus(invoices, InvoiceStatus.SENT));
        summary.setPartiallyPaidCount(countByStatus(invoices, InvoiceStatus.PARTIALLY_PAID));
        summary.setPaidCount(countByStatus(invoices, InvoiceStatus.PAID));
        summary.setOverdueCount(countByStatus(invoices, InvoiceStatus.OVERDUE));
        summary.setCancelledCount(countByStatus(invoices, InvoiceStatus.CANCELLED));
        
        return summary;
    }
    
    /**
     * Helper method to count invoices by status
     */
    private long countByStatus(List<Invoice> invoices, InvoiceStatus status) {
        return invoices.stream()
                .filter(invoice -> invoice.getStatus() == status)
                .count();
    }
    
    private void calculateInvoiceAmounts(Invoice invoice) {
        if (invoice.getItems() == null || invoice.getItems().isEmpty()) {
            invoice.setSubtotal(BigDecimal.ZERO);
            invoice.setTaxAmount(BigDecimal.ZERO);
            invoice.setTotalAmount(BigDecimal.ZERO);
            return;
        }
        
        // Calculate subtotal
        BigDecimal subtotal = invoice.getItems().stream()
                .map(item -> {
                    BigDecimal itemAmount = item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
                    if (item.getDiscountPercentage() != null && item.getDiscountPercentage().compareTo(BigDecimal.ZERO) > 0) {
                        BigDecimal discount = itemAmount.multiply(item.getDiscountPercentage())
                                .divide(BigDecimal.valueOf(100), RoundingMode.HALF_UP);
                        itemAmount = itemAmount.subtract(discount);
                    }
                    item.setAmount(itemAmount);
                    return itemAmount;
                })
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        invoice.setSubtotal(subtotal);
        
        // Calculate tax
        if (invoice.getTaxRate() != null && invoice.getTaxRate().compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal taxAmount = subtotal.multiply(invoice.getTaxRate())
                    .divide(BigDecimal.valueOf(100), RoundingMode.HALF_UP);
            invoice.setTaxAmount(taxAmount);
        } else {
            invoice.setTaxAmount(BigDecimal.ZERO);
        }
        
        // Apply discount
        if (invoice.getDiscountAmount() == null) {
            invoice.setDiscountAmount(BigDecimal.ZERO);
        }
        
        // Calculate total
        BigDecimal total = subtotal
                .add(invoice.getTaxAmount())
                .subtract(invoice.getDiscountAmount());
        invoice.setTotalAmount(total);
    }
    
    private InvoiceResponse getInvoiceResponse(Invoice invoice) {
        InvoiceResponse response = invoiceMapper.toResponse(invoice);
        
        // Debug log to verify items are being mapped
        log.debug("Invoice response items count: {}", 
                  response.getItems() != null ? response.getItems().size() : 0);
        
        if (invoice.getPayments() != null) {
            response.setPayments(
                invoice.getPayments().stream()
                        .map(invoiceMapper::toPaymentSummary)
                        .collect(Collectors.toList())
            );
        }
        
        log.debug("Invoice Response: {}", response);
        
        return response;
    }
}