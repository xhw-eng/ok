package com.drugms.controller;

import com.drugms.dao.InventoryDAO;
import com.drugms.dao.impl.InventoryDAOImpl;
import com.drugms.model.Inventory;

import java.util.List;

public class InventoryController {
    private InventoryDAO inventoryDAO = new InventoryDAOImpl();

    public void addInventory(Inventory inventory) {
        inventoryDAO.addInventory(inventory);
    }

    public List<Inventory> queryInventories(String drugId) {
        // 直接调用DAO的查询方法（关键！）
        return inventoryDAO.queryInventories(drugId);
    }

    public void updateInventory(Inventory inventory) {
        inventoryDAO.updateInventory(inventory);
    }

    public void deleteInventory(String inventoryId) {
        inventoryDAO.deleteInventory(inventoryId);
    }
}