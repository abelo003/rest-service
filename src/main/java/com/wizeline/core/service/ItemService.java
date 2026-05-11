package com.wizeline.core.service;

import com.wizeline.core.dto.ItemDto;
import java.util.List;

public sealed interface ItemService permits ItemServiceImpl {
    ItemDto createItem(ItemDto productDto);
    List<ItemDto> getAllItems();
}
