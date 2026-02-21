package com.quiipi.service;

import com.quiipi.entity.Invoice;
import com.quiipi.entity.enums.InvoiceStatus;
import com.quiipi.repository.InvoiceRepository;
import com.quiipi.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class FinancialService {
    
    private final InvoiceRepository invoiceRepository;
    private final NotificationService notificationService;
    
    @Transactional(readOnly = true)
    public BigDecimal calculateClientPendingBalance(String clientId) {
        String userId = SecurityUtils.getCurrentUserId();
        List<Invoice> invoices = invoiceRepository.findByUserIdAndClientId(userId, clientId);
        
        return invoices.stream()
                .filter(invoice -> isPendingInvoice(invoice.getStatus()))
                .map(invoice -> invoice.getTotalAmount().subtract(invoice.getAmountPaid()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
    
    @Transactional(readOnly = true)
    public BigDecimal calculateProjectPendingBalance(String projectId) {
        String userId = SecurityUtils.getCurrentUserId();
        List<Invoice> invoices = invoiceRepository.findByUserIdAndProjectId(userId, projectId);
        
        return invoices.stream()
                .filter(invoice -> isPendingInvoice(invoice.getStatus()))
                .map(invoice -> invoice.getTotalAmount().subtract(invoice.getAmountPaid()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
    
    @Transactional(readOnly = true)
    public BigDecimal calculateTotalOutstandingBalance() {
        String userId = SecurityUtils.getCurrentUserId();
        List<Invoice> invoices = invoiceRepository.findByStatusIn(
                userId, List.of(InvoiceStatus.SENT, InvoiceStatus.PARTIALLY_PAID, InvoiceStatus.OVERDUE));
        
        return invoices.stream()
                .map(Invoice::getPendingBalance)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
    
    @Transactional(readOnly = true)
    public BigDecimal calculateOverdueBalance() {
        String userId = SecurityUtils.getCurrentUserId();
        List<Invoice> invoices = invoiceRepository.findByUserIdAndStatus(userId, InvoiceStatus.OVERDUE);
        
        return invoices.stream()
                .map(Invoice::getPendingBalance)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
    
    @Transactional(readOnly = true)
    public BigDecimal calculateMonthlyRevenue(int month, int year) {
        String userId = SecurityUtils.getCurrentUserId();
        LocalDateTime start = LocalDateTime.of(year, month, 1, 0, 0);
        LocalDateTime end = start.plusMonths(1);
        
        List<Invoice> invoices = invoiceRepository.findByIssueDateBetween(userId, start, end);
        
        return invoices.stream()
                .filter(invoice -> invoice.getStatus() == InvoiceStatus.PAID)
                .map(Invoice::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
    
    @Transactional(readOnly = true)
    public BigDecimal calculateYearlyRevenue(int year) {
        String userId = SecurityUtils.getCurrentUserId();
        LocalDateTime start = LocalDateTime.of(year, 1, 1, 0, 0);
        LocalDateTime end = start.plusYears(1);
        
        List<Invoice> invoices = invoiceRepository.findByIssueDateBetween(userId, start, end);
        
        return invoices.stream()
                .filter(invoice -> invoice.getStatus() == InvoiceStatus.PAID)
                .map(Invoice::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
    
    @Scheduled(cron = "${app.scheduler.overdue-check}")
    @Transactional
    public void updateOverdueInvoices() {
        log.info("Running overdue invoices check");
        
        // Note: This runs as a scheduled job without user context
        // In a multi-user system, you'd need to handle each user separately
        // For now, we'll just log and skip - you may want to implement a different approach
        log.info("Scheduled overdue check skipped - implement user-specific logic if needed");
    }
    
    private boolean isPendingInvoice(InvoiceStatus status) {
        return status == InvoiceStatus.SENT || 
               status == InvoiceStatus.PARTIALLY_PAID || 
               status == InvoiceStatus.OVERDUE;
    }
}