package com.drugms.service;

import com.drugms.model.Inventory;
import java.util.List;

public interface InventoryService {
    void addInventory(Inventory inventory);

    Inventory getInventoryById(String inventoryId);

    List<Inventory> queryInventories(String drugId);

    void updateInventory(Inventory inventory);

    void deleteInventory(String inventoryId);

    void checkStockWarning(Inventory inventory);
}