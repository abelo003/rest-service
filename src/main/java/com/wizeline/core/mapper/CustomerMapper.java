package com.wizeline.core.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.wizeline.core.dto.CreateCustomerRequest;
import com.wizeline.core.dto.CustomerResponse;
import com.wizeline.core.entity.CustomerEntity;

@Mapper(componentModel = "spring")
public interface CustomerMapper {

    @Mapping(target = "id", ignore = true)
    CustomerEntity toEntity(CreateCustomerRequest request);

    CustomerResponse toResponse(CustomerEntity customer);

}
