package com.wizeline.core.mapper;

import com.wizeline.core.dto.ItemDto;
import com.wizeline.core.entity.ItemEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ItemMapper {
    ItemDto toDto(ItemEntity item);
    ItemEntity toEntity(ItemDto itemDto);
}