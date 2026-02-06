package com.example.backend.service;

import com.example.backend.entity.Item;
import com.example.backend.repository.ItemRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(MockitoExtension.class)
class ItemServiceTest {

    @Mock
    private ItemRepository itemRepository;

    @InjectMocks
    private ItemService itemService;

    private Item item;

    @BeforeEach
    void setUp() {
        item = new Item();
        item.setId(1L);
        item.setName("Test Item");
    }

    @Test
    void whenGetItemById_thenReturnItem() {
        when(itemRepository.findById(1L)).thenReturn(Optional.of(item));
        Optional<Item> found = itemService.getItemById(1L);
        assertThat(found).isPresent();
        assertThat(found.get().getName()).isEqualTo(item.getName());
    }

    @Test
    void whenCreateItem_thenReturnItem() {
        when(itemRepository.save(any(Item.class))).thenReturn(item);
        Item created = itemService.createItem(new Item());
        assertThat(created.getName()).isEqualTo(item.getName());
    }
}
