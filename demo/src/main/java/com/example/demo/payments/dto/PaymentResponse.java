package com.example.demo.payments.dto;

import com.example.demo.payments.entity.PaymentStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentResponse {
    
    private Long id;
    private String externalPaymentId;
    private BigDecimal amount;
    private PaymentStatus status;
    private LocalDateTime createdAt;
    private boolean isIdempotent; // Flag to indicate if this was a duplicate request
}