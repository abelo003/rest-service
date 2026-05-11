package com.wizeline.core.service;

import com.wizeline.core.dto.CheckoutRequestDto;
import com.wizeline.core.dto.OrderDto;

public interface CheckoutService {
    OrderDto performCheckout(CheckoutRequestDto checkoutRequest);
    OrderDto getPurchaseContractId(Long orderId);
}
