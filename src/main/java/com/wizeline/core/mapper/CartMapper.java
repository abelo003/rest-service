package com.wizeline.core.mapper;

import com.wizeline.core.dto.CartDto;
import com.wizeline.core.entity.CartEntity;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = {CartItemMapper.class})
public interface CartMapper {
    @Mapping(source = "userProfileEntity.id", target = "userId")
    CartDto toDto(CartEntity cart);
}