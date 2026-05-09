package com.wizeline.core.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.wizeline.core.CreateUserRequest;
import com.wizeline.core.dto.UserResponse;
import com.wizeline.core.entity.UserEntity;

@Mapper(componentModel = "spring")
public interface UserMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "password", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "active", constant = "true")
    UserEntity toEntity(CreateUserRequest request);

    @Mapping(source = "role", target = "role")
    UserResponse toResponse(UserEntity user);

}
