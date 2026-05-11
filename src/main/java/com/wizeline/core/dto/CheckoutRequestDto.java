package com.wizeline.core.dto;

public record CheckoutRequestDto(Long cartId, Long addressId, Long paymentMethodId) {}
