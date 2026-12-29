package com.novacart.inventory;

import com.novacart.inventory.controller.InventoryController;
import com.novacart.inventory.entity.InventoryItem;
import com.novacart.inventory.repository.InventoryRepository;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class InventoryControllerTest {
    private final InventoryRepository repo = mock(InventoryRepository.class);
    private final InventoryController controller = new InventoryController(repo, "http://localhost:8083");

    @Test
    void reserveReducesAvailableAndIncreasesReserved() {
        InventoryItem item = new InventoryItem();
        item.setProductId(1L);
        item.setSku("NC-HL-001");
        item.setProductName("Pour-Over Set");
        item.setQuantityAvailable(10);
        item.setQuantityReserved(0);

        when(repo.findByProductId(1L)).thenReturn(Optional.of(item));
        when(repo.save(any(InventoryItem.class))).thenAnswer(inv -> inv.getArgument(0));

        var res = controller.reserve(1L, Map.of("quantity", 3));
        assertEquals(200, res.getStatusCode().value());
        assertEquals(7, item.getQuantityAvailable());
        assertEquals(3, item.getQuantityReserved());
    }

    @Test
    void reserveRejectsWhenInsufficientStock() {
        InventoryItem item = new InventoryItem();
        item.setProductId(2L);
        item.setProductName("Espresso Maker");
        item.setQuantityAvailable(1);

        when(repo.findByProductId(2L)).thenReturn(Optional.of(item));

        var res = controller.reserve(2L, Map.of("quantity", 5));
        assertEquals(409, res.getStatusCode().value());
    }
}
