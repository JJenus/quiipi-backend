package com.quiipi.repository;

import com.quiipi.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, String> {
    
    List<Payment> findByInvoiceId(String invoiceId);
    
    List<Payment> findByInvoiceIdOrderByPaymentDateDesc(String invoiceId);
}