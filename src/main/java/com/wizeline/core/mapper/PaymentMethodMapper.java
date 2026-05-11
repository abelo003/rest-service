package com.wizeline.core.mapper;

import com.wizeline.core.dto.PaymentMethodDto;
import com.wizeline.core.entity.PaymentMethodEntity;

import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface PaymentMethodMapper {
    PaymentMethodDto toDto(PaymentMethodEntity paymentMethod);
    PaymentMethodEntity toEntity(PaymentMethodDto paymentMethodDto);
}
