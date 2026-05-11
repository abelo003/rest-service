package com.wizeline.core.controller;

import com.wizeline.core.dto.ItemDto;
import com.wizeline.core.service.ItemService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/items")
public class ItemController {

    private final ItemService itemService;

    public ItemController(ItemService itemService) {
        this.itemService = itemService;
    }

    @PostMapping
    public ResponseEntity<ItemDto> createProduct(@RequestBody ItemDto itemDto) {
        ItemDto itemProduct = itemService.createItem(itemDto);
        return new ResponseEntity<>(itemProduct, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<ItemDto>> getAllProducts() {
        return ResponseEntity.ok(itemService.getAllItems());
    }
}
