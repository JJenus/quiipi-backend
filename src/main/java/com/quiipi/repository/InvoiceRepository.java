package com.quiipi.repository;

import com.quiipi.entity.Invoice;
import com.quiipi.entity.enums.InvoiceStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface InvoiceRepository extends JpaRepository<Invoice, String> {
    
    List<Invoice> findByUserId(String userId);
    
    List<Invoice> findByUserIdAndClientId(String userId, String clientId);
    
    List<Invoice> findByUserIdAndProjectId(String userId, String projectId);
    
    List<Invoice> findByUserIdAndStatus(String userId, InvoiceStatus status);
    
    @Query("SELECT i FROM Invoice i WHERE i.userId = :userId AND i.dueDate < :date AND i.status IN :statuses")
    List<Invoice> findByDueDateBeforeAndStatusIn(@Param("userId") String userId,
                                                 @Param("date") LocalDateTime date, 
                                                 @Param("statuses") List<InvoiceStatus> statuses);
    
    @Query("SELECT i FROM Invoice i WHERE i.userId = :userId AND i.status IN :statuses")
    List<Invoice> findByStatusIn(@Param("userId") String userId,
                                 @Param("statuses") List<InvoiceStatus> statuses);
    
    @Query("SELECT SUM(i.pendingBalance) FROM Invoice i WHERE i.userId = :userId AND i.client.id = :clientId AND i.status IN :statuses")
    BigDecimal getTotalPendingBalanceForClient(@Param("userId") String userId,
                                                @Param("clientId") String clientId, 
                                                @Param("statuses") List<InvoiceStatus> statuses);
    
    @Query("SELECT i FROM Invoice i WHERE i.userId = :userId AND i.issueDate BETWEEN :start AND :end")
    List<Invoice> findByIssueDateBetween(@Param("userId") String userId,
                                         @Param("start") LocalDateTime start, 
                                         @Param("end") LocalDateTime end);
    
    boolean existsByInvoiceNumber(String invoiceNumber);
}