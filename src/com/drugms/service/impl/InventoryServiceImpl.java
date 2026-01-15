package com.drugms.service.impl;

import com.drugms.dao.InventoryDAO;
import com.drugms.dao.impl.InventoryDAOImpl;
import com.drugms.model.Inventory;
import com.drugms.service.InventoryService;

import java.util.List;

public class InventoryServiceImpl implements InventoryService {
    private InventoryDAO inventoryDAO = new InventoryDAOImpl();

    @Override
    public void addInventory(Inventory inventory) {
        validateInventory(inventory);
        inventoryDAO.addInventory(inventory);
    }

    @Override
    public Inventory getInventoryById(String inventoryId) {
        return inventoryDAO.getInventoryById(inventoryId);
    }

    @Override
    public List<Inventory> queryInventories(String drugId) {
        return inventoryDAO.queryInventories(drugId);
    }

    @Override
    public void updateInventory(Inventory inventory) {
        validateInventory(inventory);
        inventoryDAO.updateInventory(inventory);
        checkStockWarning(inventory);
    }

    @Override
    public void deleteInventory(String inventoryId) {
        inventoryDAO.deleteInventory(inventoryId);
    }

    @Override
    public void checkStockWarning(Inventory inventory) {
        if (inventory.getQuantity() <= inventory.getMinStock()) {
            System.out.println("预警：药物 " + inventory.getDrugId() + " 库存不足！");
            // 这里可以加邮件或短信提醒
        }
    }

    private void validateInventory(Inventory inventory) {
        if (inventory.getInventoryId() == null || inventory.getInventoryId().trim().isEmpty()) {
            throw new IllegalArgumentException("库存ID不能为空");
        }
        if (inventory.getDrugId() == null || inventory.getDrugId().trim().isEmpty()) {
            throw new IllegalArgumentException("药物ID不能为空");
        }
        if (inventory.getQuantity() == null || inventory.getQuantity() < 0) {
            throw new IllegalArgumentException("库存数量不能为负数");
        }
        if (inventory.getMinStock() == null || inventory.getMinStock() < 0) {
            throw new IllegalArgumentException("预警阈值不能为负数");
        }
    }
}