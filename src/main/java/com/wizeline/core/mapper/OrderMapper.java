package com.wizeline.core.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.wizeline.core.dto.OrderDto;
import com.wizeline.core.entity.OrderEntity;

@Mapper(componentModel = "spring")
public interface OrderMapper {

    @Mapping(source = "userProfile.email", target = "userEmail")
    OrderDto toDto(OrderEntity order);
    OrderEntity toEntity(OrderDto order);

}
