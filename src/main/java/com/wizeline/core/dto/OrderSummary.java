package com.wizeline.core.dto;

public class OrderSummary {
    private Long orderId;
    private String symbol;
    private java.math.BigDecimal totalAmount;
    private String customerName;

    public OrderSummary(Long orderId, String symbol, java.math.BigDecimal totalAmount, String customerName) {
        this.orderId = orderId;
        this.symbol = symbol;
        this.totalAmount = totalAmount;
        this.customerName = customerName;
    }

    public Long getOrderId() {
        return orderId;
    }

    public String getSymbol() {
        return symbol;
    }

    public java.math.BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public String getCustomerName() {
        return customerName;
    }

}
