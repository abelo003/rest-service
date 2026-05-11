package com.wizeline.core.controller;

import com.wizeline.core.dto.PaymentMethodDto;
import com.wizeline.core.service.PaymentMethodService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/profiles/{profileId}/payment-methods")
public class PaymentMethodController {

    private final PaymentMethodService paymentMethodService;

    public PaymentMethodController(PaymentMethodService paymentMethodService) {
        this.paymentMethodService = paymentMethodService;
    }

    @PostMapping
    public ResponseEntity<PaymentMethodDto> addPaymentMethod(@PathVariable Long profileId, @RequestBody PaymentMethodDto paymentMethodDto) {
        PaymentMethodDto newPaymentMethod = paymentMethodService.addPaymentMethodToProfile(profileId, paymentMethodDto);
        return new ResponseEntity<>(newPaymentMethod, HttpStatus.CREATED);
    }
}
