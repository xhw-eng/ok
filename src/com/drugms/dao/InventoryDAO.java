package com.drugms.dao;

import com.drugms.model.Inventory;
import java.util.List;

public interface InventoryDAO {
    void addInventory(Inventory inventory);

    Inventory getInventoryById(String inventoryId);

    List<Inventory> queryInventories(String drugId);

    void updateInventory(Inventory inventory);

    void deleteInventory(String inventoryId);
}