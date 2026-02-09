package com.example.demo.payments.service;

import com.example.demo.payments.entity.LedgerEntry;
import com.example.demo.payments.entity.LedgerType;
import com.example.demo.payments.repository.LedgerRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

/**
 * Ledger Service - Handles double-entry accounting
 * Every payment creates DEBIT and CREDIT entries
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class LedgerService {
    
    private final LedgerRepository ledgerRepository;
    
    /**
     * Creates ledger entries for a payment
     * DEBIT: Money leaving customer account
     * CREDIT: Money entering merchant account
     */
    public void createLedgerEntries(Long paymentId, BigDecimal amount) {
        log.info("Creating ledger entries for payment ID: {}, amount: {}", paymentId, amount);
        
        // DEBIT entry - customer account
        LedgerEntry debitEntry = LedgerEntry.builder()
                .paymentId(paymentId)
                .type(LedgerType.DEBIT)
                .amount(amount)
                .build();
        ledgerRepository.save(debitEntry);
        
        // CREDIT entry - merchant account
        LedgerEntry creditEntry = LedgerEntry.builder()
                .paymentId(paymentId)
                .type(LedgerType.CREDIT)
                .amount(amount)
                .build();
        ledgerRepository.save(creditEntry);
        
        log.info("Ledger entries created successfully for payment ID: {}", paymentId);
    }
}