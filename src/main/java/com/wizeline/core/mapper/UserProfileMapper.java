package com.wizeline.core.mapper;

import com.wizeline.core.dto.UserProfileDto;
import com.wizeline.core.entity.UserProfileEntity;

import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserProfileMapper {
    UserProfileDto toDto(UserProfileEntity userProfile);
    UserProfileEntity toEntity(UserProfileDto userProfileDto);
}
