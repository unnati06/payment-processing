package com.example.demo.payments.service;

import com.example.demo.payments.dto.PaymentRequest;
import com.example.demo.payments.dto.PaymentResponse;
import com.example.demo.payments.entity.Payment;
import com.example.demo.payments.entity.PaymentStatus;
import com.example.demo.payments.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * Payment Service - Core business logic
 * Implements idempotency and transactional integrity
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentService {
    
    private final PaymentRepository paymentRepository;
    private final LedgerService ledgerService;
    
    /**
     * Process payment with idempotency guarantee
     * 
     * IDEMPOTENCY LOGIC:
     * 1. Check if payment with externalPaymentId already exists
     * 2. If exists -> return existing payment (no double charge)
     * 3. If not -> create payment + ledger entries in single transaction
     * 
     * TRANSACTIONAL INTEGRITY:
     * @Transactional ensures payment + ledger entries are created atomically
     * If ledger creation fails, payment creation is rolled back
     */
    @Transactional
    public PaymentResponse processPayment(PaymentRequest request) {
        log.info("Processing payment for external ID: {}", request.getExternalPaymentId());
        
        // IDEMPOTENCY CHECK
        Optional<Payment> existingPayment = paymentRepository
                .findByExternalPaymentId(request.getExternalPaymentId());
        
        if (existingPayment.isPresent()) {
            log.info("Payment already exists (idempotent request) for external ID: {}", 
                    request.getExternalPaymentId());
            return mapToResponse(existingPayment.get(), true);
        }
        
        // CREATE NEW PAYMENT
        Payment payment = Payment.builder()
                .externalPaymentId(request.getExternalPaymentId())
                .amount(request.getAmount())
                .status(PaymentStatus.COMPLETED)
                .build();
        
        Payment savedPayment = paymentRepository.save(payment);
        log.info("Payment created with ID: {}", savedPayment.getId());
        
        // CREATE LEDGER ENTRIES (within same transaction)
        ledgerService.createLedgerEntries(savedPayment.getId(), savedPayment.getAmount());
        
        log.info("Payment processed successfully for external ID: {}", 
                request.getExternalPaymentId());
        
        return mapToResponse(savedPayment, false);
    }
    
    /**
     * Map Payment entity to PaymentResponse DTO
     */
    private PaymentResponse mapToResponse(Payment payment, boolean isIdempotent) {
        return PaymentResponse.builder()
                .id(payment.getId())
                .externalPaymentId(payment.getExternalPaymentId())
                .amount(payment.getAmount())
                .status(payment.getStatus())
                .createdAt(payment.getCreatedAt())
                .isIdempotent(isIdempotent)
                .build();
    }
}