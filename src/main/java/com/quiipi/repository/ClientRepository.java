package com.quiipi.repository;

import com.quiipi.entity.Client;
import com.quiipi.entity.enums.ClientStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ClientRepository extends JpaRepository<Client, String> {
    
    List<Client> findByUserId(String userId);
    
    List<Client> findByUserIdAndStatus(String userId, ClientStatus status);
    
    @Query("SELECT c FROM Client c WHERE c.userId = :userId AND " +
           "(LOWER(c.companyName) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(c.contactPerson) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(c.email) LIKE LOWER(CONCAT('%', :search, '%')))")
    List<Client> searchClients(@Param("userId") String userId, @Param("search") String search);
    
    @Query("SELECT COUNT(c) FROM Client c WHERE c.userId = :userId AND c.status = :status")
    long countByStatus(@Param("userId") String userId, @Param("status") ClientStatus status);
}