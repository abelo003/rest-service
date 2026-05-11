package com.wizeline.core.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@Entity
@Table(name = "orders")
public class OrderEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_profile_id")
    private UserProfileEntity userProfile;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderItemEntity> orderItems = new ArrayList<>();

    private BigDecimal total;
    private LocalDateTime createdAt;

    // Información de envío (copiada, no enlazada)
    private String shippingStreet;
    private String shippingCity;
    private String shippingState;
    private String shippingZipCode;

    // Información de pago (copiada, no enlazada)
    private String paymentMethodInfo; // e.g., "Visa ending in 1234"

}
