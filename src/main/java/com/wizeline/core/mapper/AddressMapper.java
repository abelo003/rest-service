package com.wizeline.core.mapper;

import com.wizeline.core.dto.AddressDto;
import com.wizeline.core.entity.AddressEntity;

import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface AddressMapper {
    AddressDto toDto(AddressEntity address);
    AddressEntity toEntity(AddressDto addressDto);
}
