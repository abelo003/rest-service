package com.wizeline.core.service;

import java.util.List;

import com.wizeline.core.dto.AddItemRequestDto;
import com.wizeline.core.dto.CartDto;

public sealed interface CartService permits CartServiceImpl {

    CartDto createCart(Long profileId);
    CartDto getCart(Long cartId);
    CartDto addItemToCart(Long cartId, List<AddItemRequestDto> items);
}
