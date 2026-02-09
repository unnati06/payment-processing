package com.example.demo.payments;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Payment Processing Service
 * 
 * Features:
 * - Single POST /payments endpoint
 * - Idempotency guarantee (no double charges)
 * - Transactional integrity (payment + ledger atomic)
 * - Double-entry ledger (DEBIT/CREDIT)
 */
@SpringBootApplication
public class PaymentServiceApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(PaymentServiceApplication.class, args);
    }
}