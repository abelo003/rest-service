package com.wizeline.core.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;

@Data
@Entity
@Table(name = "order_items")
public class OrderItemEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id")
    private OrderEntity order;

    private Long itemId; // Copia del ID del producto
    private String itemName; // Copia del nombre
    private int quantity;
    private BigDecimal priceAtPurchase; // Precio en el momento de la compra

}
