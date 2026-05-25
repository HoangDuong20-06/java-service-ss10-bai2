package org.test.bai2.dto;

import lombok.Data;

@Data
public class PaymentDto {
    private Long orderId;
    private Long userId;
    private Double amount;
}
