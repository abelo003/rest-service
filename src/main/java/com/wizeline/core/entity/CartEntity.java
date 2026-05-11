package com.wizeline.core.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@Entity
@Table(name = "carts")
@NoArgsConstructor
public class CartEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_profile_id")
    private UserProfileEntity userProfileEntity;
    @OneToMany(mappedBy = "cart", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CartItemEntity> items = new ArrayList<>();

    public void addItem(CartItemEntity item) {
        items.add(item);
        item.setCart(this);
    }

    public void updateItemQuantity(Long itemId, int additionalQuantity) {
        items.stream()
                .filter(ci -> ci.getItem().getId().equals(itemId))
                .findFirst()
                .ifPresent(ci ->
                        ci.setQuantity(ci.getQuantity() + additionalQuantity));
    }

}