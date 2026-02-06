package com.example.backend.controller;

import com.example.backend.dto.ItemDto;
import com.example.backend.mapper.ItemMapper;
import com.example.backend.service.ItemService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/items")
@RequiredArgsConstructor
@Slf4j
public class ItemController {

    private final ItemService itemService;
    private final ItemMapper itemMapper;

    @GetMapping
    public List<ItemDto> getAllItems() {
        log.info("GET /api/items - Fetching all items");
        return itemService.getAllItems()
                .stream()
                .map(itemMapper::toDto)
                .collect(Collectors.toList());
    }

    @GetMapping("/{id}")
    public ItemDto getItemById(@PathVariable Long id) {
        log.info("GET /api/items/{} - Fetching item by id", id);
        return itemService.getItemById(id)
                .map(itemMapper::toDto)
                .orElseThrow(() -> new IllegalArgumentException("Item not found: " + id));
    }

    @PostMapping
    public ItemDto createItem(@RequestBody ItemDto itemDto) {
        log.info("POST /api/items - Creating new item: {}", itemDto.getName());
        var item = itemMapper.toEntity(itemDto);
        var savedItem = itemService.createItem(item);
        return itemMapper.toDto(savedItem);
    }

    @PutMapping("/{id}")
    public ItemDto updateItem(@PathVariable Long id, @RequestBody ItemDto itemDto) {
        log.info("PUT /api/items/{} - Updating item", id);
        var item = itemMapper.toEntity(itemDto);
        var updatedItem = itemService.updateItem(id, item);
        return itemMapper.toDto(updatedItem);
    }

    @DeleteMapping("/{id}")
    public void deleteItem(@PathVariable Long id) {
        log.info("DELETE /api/items/{} - Deleting item", id);
        itemService.deleteItem(id);
    }

}
