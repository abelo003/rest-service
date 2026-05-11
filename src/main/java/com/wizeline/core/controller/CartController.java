package com.wizeline.core.controller;

import java.util.List;

import com.wizeline.core.dto.AddItemRequestDto;
import com.wizeline.core.dto.CartDto;
import com.wizeline.core.service.CartService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/carts")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @GetMapping("/{cartId}")
    public ResponseEntity<CartDto> getCart(@PathVariable Long cartId) {
        return ResponseEntity.ok(cartService.getCart(cartId));
    }

    @PostMapping
    public ResponseEntity<CartDto> createCart(@RequestBody CartDto cartDto) {
        CartDto newCart = cartService.createCart(cartDto.userId());
        return ResponseEntity.ok(newCart);
    }

    @PostMapping("/{cartId}/items")
    public ResponseEntity<CartDto> addItemToCart(
            @PathVariable Long cartId, @RequestBody List<AddItemRequestDto> items) {
        CartDto updatedCart = cartService.addItemToCart(cartId, items);
        return ResponseEntity.ok(updatedCart);
    }
}
