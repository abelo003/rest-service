package com.wizeline.core.dto;

import java.math.BigDecimal;
import java.util.List;

public class OrderResponse {

    private Long id;
    private String symbol;
    private BigDecimal totalAmount;
    private String status;
    private String customerName;
    private List<ItemDto> items;

    public OrderResponse(Long id, String symbol, BigDecimal totalAmount, String status, String customerName, List<ItemDto> items) {
        this.id = id;
        this.symbol = symbol;
        this.totalAmount = totalAmount;
        this.status = status;
        this.customerName = customerName;
        this.items = items;
    }

    public Long getId() {
        return id;
    }

    public String getSymbol() {
        return symbol;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public String getStatus() {
        return status;
    }

    public String getCustomerName() {
        return customerName;
    }

    public List<ItemDto> getItems() {
        return items;
    }

    public static class ItemDto {
        private String productName;
        private Integer quantity;
        private BigDecimal price;

        public ItemDto(String productName, Integer quantity, BigDecimal price) {
            this.productName = productName;
            this.quantity = quantity;
            this.price = price;
        }

        public String getProductName() {
            return productName;
        }

        public Integer getQuantity() {
            return quantity;
        }

        public BigDecimal getPrice() {
            return price;
        }
    }


}
