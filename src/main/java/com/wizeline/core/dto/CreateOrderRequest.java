package com.wizeline.core.dto;

import java.math.BigDecimal;

public record CreateOrderRequest(
        String symbol,
        BigDecimal totalAmount,
        Long customerId
    ) {
}
