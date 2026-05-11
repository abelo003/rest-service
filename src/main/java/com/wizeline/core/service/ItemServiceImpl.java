package com.wizeline.core.service;

import com.wizeline.core.dto.ItemDto;
import com.wizeline.core.entity.ItemEntity;
import com.wizeline.core.mapper.ItemMapper;
import com.wizeline.core.repository.ItemRepository;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public final class ItemServiceImpl implements ItemService {

    private final ItemRepository itemRepository;
    private final ItemMapper itemMapper;

    @Override
    public ItemDto createItem(ItemDto itemDto) {
        ItemEntity item = itemMapper.toEntity(itemDto);
        ItemEntity savedItem = itemRepository.save(item);
        return itemMapper.toDto(savedItem);
    }

    @Override
    public List<ItemDto> getAllItems() {
        return itemRepository.findAll().stream()
                .map(itemMapper::toDto)
                .collect(Collectors.toList());
    }
}
