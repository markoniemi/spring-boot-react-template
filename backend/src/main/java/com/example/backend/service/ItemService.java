package com.example.backend.service;

import com.example.backend.entity.Item;
import com.example.backend.repository.ItemRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class ItemService {

    private final ItemRepository itemRepository;

    public Item createItem(Item item) {
        log.debug("Creating item: {}", item.getName());
        return itemRepository.save(item);
    }

    public Optional<Item> getItemById(Long id) {
        log.debug("Fetching item with id: {}", id);
        return itemRepository.findById(id);
    }

    public List<Item> getAllItems() {
        log.debug("Fetching all items");
        return itemRepository.findAllByOrderByCreatedAtDesc();
    }

    public Item updateItem(Long id, Item item) {
        log.debug("Updating item with id: {}", id);
        return itemRepository.findById(id)
                .map(existing -> {
                    existing.setName(item.getName());
                    existing.setDescription(item.getDescription());
                    return itemRepository.save(existing);
                })
                .orElseThrow(() -> new IllegalArgumentException("Item not found: " + id));
    }

    public void deleteItem(Long id) {
        log.debug("Deleting item with id: {}", id);
        itemRepository.deleteById(id);
    }

}
