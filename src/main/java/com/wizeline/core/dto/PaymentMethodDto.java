package com.wizeline.core.dto;

public record PaymentMethodDto(Long id, String cardHolderName, String cardNumber, String expiryDate) {}
