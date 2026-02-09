package com.example.demo.payments.controller;

import com.example.demo.payments.dto.PaymentRequest;
import com.example.demo.payments.dto.PaymentResponse;
import com.example.demo.payments.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Payment Controller - Single endpoint for payment processing
 * POST /payments - Process a payment with idempotency guarantee
 */
@RestController
@RequestMapping("/payments")
@RequiredArgsConstructor
@Slf4j
public class PaymentController {
    
    private final PaymentService paymentService;
    
    /**
     * Process a payment
     * 
     * Idempotency: Same externalPaymentId returns same result (no double charge)
     * Transactional: Payment + Ledger entries created atomically
     * 
     * @param request Payment details (externalPaymentId, amount)
     * @return PaymentResponse with payment details and idempotency flag
     */
    @PostMapping
    public ResponseEntity<PaymentResponse> processPayment(@Valid @RequestBody PaymentRequest request) {
        log.info("Received payment request: {}", request.getExternalPaymentId());
        
        PaymentResponse response = paymentService.processPayment(request);
        
        // Return 201 for new payments, 200 for idempotent requests
        HttpStatus status = response.isIdempotent() ? HttpStatus.OK : HttpStatus.CREATED;
        
        return ResponseEntity.status(status).body(response);
    }
}