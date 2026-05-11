package com.wizeline.core.controller;

import com.wizeline.core.dto.CheckoutRequestDto;
import com.wizeline.core.dto.OrderDto;
import com.wizeline.core.service.CheckoutService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/checkout")
public class CheckoutController {

    private final CheckoutService checkoutService;

    public CheckoutController(CheckoutService checkoutService) {
        this.checkoutService = checkoutService;
    }

    @PostMapping
    public ResponseEntity<OrderDto> checkout(@RequestBody CheckoutRequestDto checkoutRequest) {
        OrderDto order = checkoutService.performCheckout(checkoutRequest);
        return ResponseEntity.ok(order);
    }

    @GetMapping("{pcid}")
    public ResponseEntity<OrderDto> getPCID(@PathVariable Long pcid) {
        OrderDto order = checkoutService.getPurchaseContractId(pcid);
        return ResponseEntity.ok(order);
    }
}
