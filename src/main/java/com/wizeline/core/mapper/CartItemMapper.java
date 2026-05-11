package com.wizeline.core.mapper;

import com.wizeline.core.dto.CartItemDto;
import com.wizeline.core.entity.CartItemEntity;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CartItemMapper {
    @Mapping(source = "item.id", target = "id")
    @Mapping(source = "item.name", target = "name")
    @Mapping(source = "item.description", target = "description")
    CartItemDto toDto(CartItemEntity cartItem);
}
