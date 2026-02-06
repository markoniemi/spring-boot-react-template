package com.example.backend.controller;

import com.example.backend.dto.ItemDto;
import com.example.backend.mapper.ItemMapper;
import com.example.backend.service.ItemService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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
    public ResponseEntity<List<ItemDto>> getAllItems() {
        log.info("GET /api/items - Fetching all items");
        List<ItemDto> items = itemService.getAllItems()
                .stream()
                .map(itemMapper::toDto)
                .collect(Collectors.toList());
        return ResponseEntity.ok(items);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ItemDto> getItemById(@PathVariable Long id) {
        log.info("GET /api/items/{} - Fetching item by id", id);
        return itemService.getItemById(id)
                .map(item -> ResponseEntity.ok(itemMapper.toDto(item)))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<ItemDto> createItem(@RequestBody ItemDto itemDto) {
        log.info("POST /api/items - Creating new item: {}", itemDto.getName());
        var item = itemMapper.toEntity(itemDto);
        var savedItem = itemService.createItem(item);
        return ResponseEntity.status(HttpStatus.CREATED).body(itemMapper.toDto(savedItem));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ItemDto> updateItem(@PathVariable Long id, @RequestBody ItemDto itemDto) {
        log.info("PUT /api/items/{} - Updating item", id);
        try {
            var item = itemMapper.toEntity(itemDto);
            var updatedItem = itemService.updateItem(id, item);
            return ResponseEntity.ok(itemMapper.toDto(updatedItem));
        } catch (IllegalArgumentException e) {
            log.warn("Item not found: {}", id);
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteItem(@PathVariable Long id) {
        log.info("DELETE /api/items/{} - Deleting item", id);
        itemService.deleteItem(id);
        return ResponseEntity.noContent().build();
    }

}
