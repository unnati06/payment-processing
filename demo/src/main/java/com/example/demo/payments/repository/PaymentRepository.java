package com.example.demo.payments.repository;

import com.example.demo.payments.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {
    
    /**
     * Find payment by external payment ID (for idempotency check)
     */
    Optional<Payment> findByExternalPaymentId(String externalPaymentId);
}