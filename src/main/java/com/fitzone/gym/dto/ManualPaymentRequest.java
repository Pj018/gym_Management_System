package com.fitzone.gym.dto;

import lombok.Data;

@Data
public class ManualPaymentRequest {
    private Long memberId;
    private Double amount;
    private String paymentMethod;
    private String transactionId;
}
