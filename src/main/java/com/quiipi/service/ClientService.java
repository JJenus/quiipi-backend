package com.quiipi.service;

import com.quiipi.dto.*;
import com.quiipi.entity.Client;
import com.quiipi.entity.enums.ClientStatus;
import com.quiipi.exception.ResourceNotFoundException;
import com.quiipi.exception.UnauthorizedException;
import com.quiipi.mapper.ClientMapper;
import com.quiipi.repository.ClientRepository;
import com.quiipi.repository.InvoiceRepository;
import com.quiipi.repository.ProjectRepository;
import com.quiipi.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ClientService {
    
    private final ClientRepository clientRepository;
    private final ProjectRepository projectRepository;
    private final InvoiceRepository invoiceRepository;
    private final ClientMapper clientMapper;
    private final FinancialService financialService;
    
    @Transactional
    public ClientResponse createClient(ClientCreateRequest request) {
        String userId = SecurityUtils.getCurrentUserId();
        log.info("Creating new client: {} for user: {}", request.getCompanyName(), userId);
        
        Client client = clientMapper.toEntity(request);
        client.setUserId(userId);
        client.setStatus(ClientStatus.ACTIVE);
        
        Client savedClient = clientRepository.save(client);
        
        return getClientResponse(savedClient);
    }
    
    @Transactional(readOnly = true)
    public ClientResponse getClient(String id) {
        String userId = SecurityUtils.getCurrentUserId();
        Client client = findClientByIdAndUser(id, userId);
        return getClientResponse(client);
    }
    
    @Transactional(readOnly = true)
    public List<ClientSummaryDto> getAllClients(String search, String status) {
        String userId = SecurityUtils.getCurrentUserId();
        List<Client> clients;
        
        if (search != null && !search.isEmpty()) {
            clients = clientRepository.searchClients(userId, search);
        } else if (status != null && !status.isEmpty()) {
            clients = clientRepository.findByUserIdAndStatus(userId, ClientStatus.valueOf(status));
        } else {
            clients = clientRepository.findByUserId(userId);
        }
        
        return clients.stream()
                .map(this::mapToSummaryDto)
                .collect(Collectors.toList());
    }
    
    @Transactional
    public ClientResponse updateClient(String id, ClientUpdateRequest request) {
        String userId = SecurityUtils.getCurrentUserId();
        log.info("Updating client with id: {}", id);
        
        Client client = findClientByIdAndUser(id, userId);
        clientMapper.updateEntity(request, client);
        
        Client updatedClient = clientRepository.save(client);
        
        return getClientResponse(updatedClient);
    }
    
    @Transactional
    public void deleteClient(String id) {
        String userId = SecurityUtils.getCurrentUserId();
        log.info("Deleting client with id: {}", id);
        
        Client client = findClientByIdAndUser(id, userId);
        client.setStatus(ClientStatus.INACTIVE);
        clientRepository.save(client);
    }
    
    @Transactional(readOnly = true)
    public ClientFinancialSummary getClientFinancialSummary(String id) {
        String userId = SecurityUtils.getCurrentUserId();
        Client client = findClientByIdAndUser(id, userId);
        
        ClientFinancialSummary summary = new ClientFinancialSummary();
        
        // Calculate financial data
        BigDecimal totalInvoiced = client.getInvoices() != null ? 
                client.getInvoices().stream()
                        .map(invoice -> invoice.getTotalAmount())
                        .reduce(BigDecimal.ZERO, BigDecimal::add) : BigDecimal.ZERO;
        
        BigDecimal totalPaid = client.getInvoices() != null ?
                client.getInvoices().stream()
                        .map(invoice -> invoice.getAmountPaid() != null ? invoice.getAmountPaid() : BigDecimal.ZERO)
                        .reduce(BigDecimal.ZERO, BigDecimal::add) : BigDecimal.ZERO;
        
        summary.setTotalInvoiced(totalInvoiced);
        summary.setTotalPaid(totalPaid);
        summary.setPendingBalance(totalInvoiced.subtract(totalPaid));
        
        // Get recent invoices and payments
        if (client.getInvoices() != null) {
            summary.setRecentInvoices(
                client.getInvoices().stream()
                        .limit(5)
                        .map(clientMapper::toInvoiceSummary)
                        .collect(Collectors.toList())
            );
        }
        
        return summary;
    }
    
    @Transactional(readOnly = true)
    public List<ClientSummaryDto> getClientsWithPendingBalances() {
        String userId = SecurityUtils.getCurrentUserId();
        List<Client> clients = clientRepository.findByUserIdAndStatus(userId, ClientStatus.ACTIVE);
        
        return clients.stream()
                .map(client -> {
                    ClientSummaryDto dto = clientMapper.toSummaryDto(client);
                    BigDecimal pendingBalance = financialService.calculateClientPendingBalance(client.getId());
                    dto.setPendingBalance(pendingBalance != null ? pendingBalance : BigDecimal.ZERO);
                    return dto;
                })
                .filter(dto -> dto.getPendingBalance().compareTo(BigDecimal.ZERO) > 0)
                .collect(Collectors.toList());
    }
    
    private Client findClientByIdAndUser(String id, String userId) {
        Client client = clientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Client not found with id: " + id));
        
        // Verify ownership
        if (!client.getUserId().equals(userId)) {
            throw new UnauthorizedException("You don't have permission to access this client");
        }
        
        return client;
    }
    
    private ClientResponse getClientResponse(Client client) {
        ClientResponse response = clientMapper.toResponse(client);
        
        // Calculate additional fields
        response.setProjectCount(client.getProjects() != null ? client.getProjects().size() : 0);
        
        BigDecimal pendingBalance = financialService.calculateClientPendingBalance(client.getId());
        response.setTotalPendingBalance(pendingBalance != null ? pendingBalance : BigDecimal.ZERO);
        
        if (client.getProjects() != null) {
            response.setActiveProjects(
                client.getProjects().stream()
                        .filter(p -> p.getStatus() != null && 
                                (p.getStatus().name().equals("IN_PROGRESS") || 
                                 p.getStatus().name().equals("PLANNING")))
                        .map(clientMapper::toProjectSummary)
                        .collect(Collectors.toList())
            );
        }
        
        return response;
    }
    
    private ClientSummaryDto mapToSummaryDto(Client client) {
        ClientSummaryDto dto = clientMapper.toSummaryDto(client);
        
        BigDecimal pendingBalance = financialService.calculateClientPendingBalance(client.getId());
        dto.setPendingBalance(pendingBalance != null ? pendingBalance : BigDecimal.ZERO);
        
        if (client.getProjects() != null) {
            dto.setActiveProjectsCount(
                (int) client.getProjects().stream()
                        .filter(p -> p.getStatus() != null && 
                                (p.getStatus().name().equals("IN_PROGRESS") || 
                                 p.getStatus().name().equals("PLANNING")))
                        .count()
            );
        }
        
        // Count overdue invoices
        if (client.getInvoices() != null) {
            dto.setOverdueInvoicesCount(
                (int) client.getInvoices().stream()
                        .filter(i -> i.getStatus() != null && i.getStatus().name().equals("OVERDUE"))
                        .count()
            );
        }
        
        return dto;
    }
}