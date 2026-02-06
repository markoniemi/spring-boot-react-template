package com.example.backend.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.example.backend.entity.Item;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

@DataJpaTest
class ItemRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private ItemRepository itemRepository;

    @Test
    void findByName() {
        Item item = new Item();
        item.setName("Test Item");
        item.setDescription("This is a test item.");
        entityManager.persist(item);
        entityManager.flush();

        Item found = itemRepository.findByName(item.getName());

        assertEquals(item.getName(), found.getName());
    }
}
