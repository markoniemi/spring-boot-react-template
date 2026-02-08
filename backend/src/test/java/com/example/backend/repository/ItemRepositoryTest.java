package com.example.backend.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.example.backend.IntegrationTestBase;
import com.example.backend.entity.Item;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.transaction.annotation.Transactional;

@Transactional
class ItemRepositoryTest extends IntegrationTestBase {

    @Autowired
    private ItemRepository itemRepository;

    @Test
    void findByName() {
        Item item = new Item();
        item.setName("Test Item");
        item.setDescription("This is a test item.");
        itemRepository.save(item);

        Item found = itemRepository.findByName(item.getName());

        assertEquals(item.getName(), found.getName());
    }
}
