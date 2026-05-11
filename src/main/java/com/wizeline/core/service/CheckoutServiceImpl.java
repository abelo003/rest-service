package com.wizeline.core.service;

import com.wizeline.core.dto.CheckoutRequestDto;
import com.wizeline.core.dto.OrderDto;
import com.wizeline.core.entity.*;
import com.wizeline.core.mapper.OrderMapper;
import com.wizeline.core.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@AllArgsConstructor
public class CheckoutServiceImpl implements CheckoutService {

    private final CartRepository cartRepository;
    private final AddressRepository addressRepository;
    private final PaymentMethodRepository paymentMethodRepository;
    private final OrderRepository orderRepository;
    private final OrderMapper orderMapper;
    private final KafkaProducerService kafkaProducerService;
    private final CartItemRepository cartItemRepository;

    @Override
    @Transactional
    public OrderDto performCheckout(CheckoutRequestDto checkoutRequest) {
        log.info("Performing checkout");
//        CartEntity cart = cartRepository.findById(checkoutRequest.cartId())
//                .orElseThrow(() -> new RuntimeException("Cart not found"));
        //Performing with JPA
        CartEntity cart = cartRepository.findCartWithItems(checkoutRequest.cartId())
                .orElseThrow(() -> new RuntimeException("Cart not found"));
        AddressEntity address = addressRepository.findById(checkoutRequest.addressId())
                .orElseThrow(() -> new RuntimeException("Address not found"));
        PaymentMethodEntity paymentMethod = paymentMethodRepository.findById(checkoutRequest.paymentMethodId())
                .orElseThrow(() -> new RuntimeException("Payment method not found"));
        log.info("Cart, Address and Payment were found.");
        UserProfileEntity userProfile = cart.getUserProfileEntity();
        if (!address.getUserProfile().getId().equals(userProfile.getId()) || !paymentMethod.getUserProfile().getId().equals(userProfile.getId())) {
            throw new IllegalStateException("Address or Payment Method does not belong to the user.");
        }

        if (cart.getItems().isEmpty()) {
            throw new IllegalStateException("Cannot checkout an empty cart.");
        }

        log.info("Creating order");
        // Crear la Orden
        OrderEntity order = new OrderEntity();
        order.setUserProfile(userProfile);
        order.setCreatedAt(LocalDateTime.now());

        // Copiar información de envío y pago
        order.setShippingStreet(address.getStreet());
        order.setShippingCity(address.getCity());
        order.setShippingState(address.getState());
        order.setShippingZipCode(address.getZipCode());
        order.setPaymentMethodInfo("Card ending in " + paymentMethod.getCardNumber().substring(paymentMethod.getCardNumber().length() - 4));

        // Crear OrderItems a partir de CartItems
        List<OrderItemEntity> orderItems = cart.getItems().stream().map(cartItem -> {
            OrderItemEntity orderItem = new OrderItemEntity();
            orderItem.setOrder(order);
            orderItem.setItemId(cartItem.getItem().getId());
            orderItem.setItemName(cartItem.getItem().getName());
            orderItem.setQuantity(cartItem.getQuantity());
            orderItem.setPriceAtPurchase(cartItem.getItem().getPrice()); // Precio actual del producto
            return orderItem;
        }).collect(Collectors.toList());

        order.setOrderItems(orderItems);

        // Calcular total
        BigDecimal total = orderItems.stream()
                .map(item -> item.getPriceAtPurchase().multiply(new BigDecimal(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        order.setTotal(total);

        // Guardar la orden (esto guardará los OrderItems en cascada)
        OrderEntity savedOrder = orderRepository.save(order);

        // 1. Borras directamente los elementos en la base de datos con un solo query
        cartItemRepository.deleteByCartId(cart.getId());

        // 2. Limpias la lista en memoria para mantener el objeto Java sincronizado
        // Ya no borra usando delete from cart_items where id=? por cada item.
        //cart.getItems().clear();
        cartRepository.save(cart);

        // Aquí se podría llamar a un servicio de Kafka si se quisiera
        kafkaProducerService.sendMessage("Order created with id: " + savedOrder.getId());

        return orderMapper.toDto(savedOrder);
    }

    @Override
    public OrderDto getPurchaseContractId(Long orderId) {
        OrderEntity order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        return orderMapper.toDto(order);
    }

}
