package com.wizeline.core.service;

import com.wizeline.core.dto.PaymentMethodDto;

public interface PaymentMethodService {
    PaymentMethodDto addPaymentMethodToProfile(Long profileId, PaymentMethodDto paymentMethodDto);
}
