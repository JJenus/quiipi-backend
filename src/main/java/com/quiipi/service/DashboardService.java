package com.quiipi.service;

import com.quiipi.dto.*;
import com.quiipi.entity.Project;
import com.quiipi.entity.Subscription;
import com.quiipi.entity.enums.ClientStatus;
import com.quiipi.entity.enums.InvoiceStatus;
import com.quiipi.entity.enums.ProjectStatus;
import com.quiipi.entity.enums.SubscriptionType;
import com.quiipi.repository.*;
import com.quiipi.entity.Invoice;
import com.quiipi.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class DashboardService {
    
    private final ClientRepository clientRepository;
    private final ProjectRepository projectRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final InvoiceRepository invoiceRepository;
    private final FinancialService financialService;
    
    @Transactional(readOnly = true)
    public DashboardSummaryResponse getDashboardSummary() {
        String userId = SecurityUtils.getCurrentUserId();
        log.info("Generating dashboard summary for user: {}", userId);
        
        DashboardSummaryResponse response = new DashboardSummaryResponse();
        
        // Financial overview
        response.setTotalOutstandingBalance(financialService.calculateTotalOutstandingBalance());
        response.setOverdueBalance(financialService.calculateOverdueBalance());
        
        LocalDateTime now = LocalDateTime.now();
        response.setMonthlyRevenue(financialService.calculateMonthlyRevenue(now.getMonthValue(), now.getYear()));
        response.setYearlyRevenue(financialService.calculateYearlyRevenue(now.getYear()));
        
        // Counts
        response.setActiveClientsCount((int) clientRepository.countByStatus(userId, ClientStatus.ACTIVE));
        
        List<Project> activeProjects = projectRepository.findByUserIdAndStatus(userId, ProjectStatus.IN_PROGRESS);
        response.setActiveProjectsCount(activeProjects.size());
        
        List<Invoice> pendingInvoices = invoiceRepository.findByStatusIn(
                userId, List.of(InvoiceStatus.SENT, InvoiceStatus.PARTIALLY_PAID));
        response.setPendingInvoicesCount(pendingInvoices.size());
        
        List<Invoice> overdueInvoices = invoiceRepository.findByUserIdAndStatus(userId, InvoiceStatus.OVERDUE);
        response.setOverdueInvoicesCount(overdueInvoices.size());
        
        // Expiring items
        response.setExpiringSubscriptions(getExpiringSubscriptions());
        response.setExpiringDomains(getExpiringDomains());
        response.setProjectDeadlines(getUpcomingDeadlines());
        
        // Chart data
        response.setRevenueByMonth(getRevenueByMonth());
        response.setInvoicesByStatus(getInvoicesByStatus());
        
        return response;
    }
    
    @Transactional(readOnly = true)
    public List<ExpiringItemDto> getExpiringSubscriptions() {
        String userId = SecurityUtils.getCurrentUserId();
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime thirtyDays = now.plusDays(30);
        
        List<Subscription> subscriptions = subscriptionRepository.findByExpiryDateBetween(userId, now, thirtyDays);
        
        return subscriptions.stream()
                .map(sub -> {
                    ExpiringItemDto dto = new ExpiringItemDto();
                    dto.setId(sub.getId());
                    dto.setType(sub.getType().name());
                    dto.setName(sub.getName());
                    dto.setRelatedTo(sub.getClient() != null ? sub.getClient().getCompanyName() : 
                                     (sub.getProject() != null ? sub.getProject().getName() : "N/A"));
                    dto.setExpiryDate(sub.getExpiryDate());
                    return dto;
                })
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public List<ExpiringItemDto> getExpiringDomains() {
        String userId = SecurityUtils.getCurrentUserId();
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime thirtyDays = now.plusDays(30);
        
        List<Subscription> domains = subscriptionRepository.findExpiringDomains(userId, SubscriptionType.DOMAIN, thirtyDays);
        
        return domains.stream()
                .map(domain -> {
                    ExpiringItemDto dto = new ExpiringItemDto();
                    dto.setId(domain.getId());
                    dto.setType("DOMAIN");
                    dto.setName(domain.getDomainName() != null ? domain.getDomainName() : domain.getName());
                    dto.setRelatedTo(domain.getClient() != null ? domain.getClient().getCompanyName() : 
                                     (domain.getProject() != null ? domain.getProject().getName() : "N/A"));
                    dto.setExpiryDate(domain.getExpiryDate());
                    return dto;
                })
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public List<ExpiringItemDto> getUpcomingDeadlines() {
        String userId = SecurityUtils.getCurrentUserId();
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime fourteenDays = now.plusDays(14);
        
        List<Project> projects = projectRepository.findByDeadlineBetweenAndStatusNot(
                userId, now, fourteenDays, ProjectStatus.COMPLETED);
        
        return projects.stream()
                .map(project -> {
                    ExpiringItemDto dto = new ExpiringItemDto();
                    dto.setId(project.getId());
                    dto.setType("PROJECT_DEADLINE");
                    dto.setName(project.getName());
                    dto.setRelatedTo(project.getClient().getCompanyName());
                    dto.setExpiryDate(project.getDeadline());
                    return dto;
                })
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public List<ChartDataPoint> getRevenueByMonth() {
        String userId = SecurityUtils.getCurrentUserId();
        List<ChartDataPoint> data = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();
        
        // Get last 12 months
        for (int i = 11; i >= 0; i--) {
            LocalDateTime month = now.minusMonths(i);
            YearMonth yearMonth = YearMonth.from(month);
            
            BigDecimal revenue = financialService.calculateMonthlyRevenue(
                    month.getMonthValue(), month.getYear());
            
            data.add(new ChartDataPoint(
                    yearMonth.toString(),
                    revenue != null ? revenue : BigDecimal.ZERO
            ));
        }
        
        return data;
    }
    
    @Transactional(readOnly = true)
    public List<ChartDataPoint> getInvoicesByStatus() {
        String userId = SecurityUtils.getCurrentUserId();
        List<ChartDataPoint> data = new ArrayList<>();
        
        for (InvoiceStatus status : InvoiceStatus.values()) {
            List<Invoice> invoices = invoiceRepository.findByUserIdAndStatus(userId, status);
            BigDecimal total = invoices.stream()
                    .map(Invoice::getTotalAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            
            data.add(new ChartDataPoint(status.name(), total));
        }
        
        return data;
    }
    
    @Transactional(readOnly = true)
    public List<ClientSummaryDto> getClientsWithPendingBalances() {
        String userId = SecurityUtils.getCurrentUserId();
        List<ClientSummaryDto> result = new ArrayList<>();
        
        clientRepository.findByUserIdAndStatus(userId, ClientStatus.ACTIVE)
                .forEach(client -> {
                    BigDecimal pendingBalance = financialService.calculateClientPendingBalance(client.getId());
                    if (pendingBalance.compareTo(BigDecimal.ZERO) > 0) {
                        ClientSummaryDto dto = new ClientSummaryDto();
                        dto.setId(client.getId());
                        dto.setCompanyName(client.getCompanyName());
                        dto.setContactPerson(client.getContactPerson());
                        dto.setEmail(client.getEmail());
                        dto.setStatus(client.getStatus());
                        dto.setPendingBalance(pendingBalance);
                        result.add(dto);
                    }
                });
        
        return result;
    }
}