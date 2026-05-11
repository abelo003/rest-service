package com.wizeline.core.entity;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "cart_items")
public class CartItemEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE) // ← cambia a SEQUENCE
    @SequenceGenerator(
            name = "cart_item_seq",
            sequenceName = "cart_item_sequence",
            allocationSize = 50  // pre-aloca 50 IDs — reduce queries al sequence
    )
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cart_id")
    private CartEntity cart;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "item_id")
    private ItemEntity item;

    private int quantity;
}