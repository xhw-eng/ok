package com.drugms.dao.impl;

import com.drugms.dao.InventoryDAO;
import com.drugms.model.Inventory;
import com.drugms.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class InventoryDAOImpl implements InventoryDAO {
    // ========== 核心修改1：入库更新库存（新增warehouse参数，按drug_id+warehouse精准更新） ==========
    public void updateInventoryInStock(String drugId, int quantity, String warehouse) {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            conn.setAutoCommit(false); // 开启事务

            // 关键修改：按drug_id + warehouse双条件查询库存（精准定位某仓库的该药品）
            String querySql = "SELECT inventory_id, quantity FROM inventory WHERE drug_id=? AND warehouse=?";
            PreparedStatement ps1 = conn.prepareStatement(querySql);
            ps1.setString(1, drugId);
            ps1.setString(2, warehouse); // 新增：传入仓库参数
            ResultSet rs = ps1.executeQuery();

            if (rs.next()) {
                // 2. 有库存记录，累加数量（quantity=quantity+? 保证累加，不是覆盖）
                String updateSql = "UPDATE inventory SET quantity=quantity+?, last_updated=NOW() WHERE inventory_id=?";
                PreparedStatement ps2 = conn.prepareStatement(updateSql);
                ps2.setInt(1, quantity);
                ps2.setString(2, rs.getString("inventory_id"));
                ps2.executeUpdate();
            } else {
                // 3. 无库存记录，抛出异常（需先添加库存基础记录）
                throw new RuntimeException("药品【" + drugId + "】在【" + warehouse + "】无基础库存记录，请先添加库存！");
            }

            conn.commit(); // 提交事务
        } catch (SQLException e) {
            try {
                if (conn != null)
                    conn.rollback();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            e.printStackTrace();
            throw new RuntimeException("入库更新库存失败：" + e.getMessage());
        } finally {
            try {
                if (conn != null) {
                    conn.setAutoCommit(true);
                    conn.close();
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    // ========== 核心修改2：出库更新库存（新增warehouse参数，按drug_id+warehouse精准更新） ==========
    public void updateInventoryOutStock(String drugId, int quantity, String warehouse) {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            conn.setAutoCommit(false); // 开启事务

            // 关键修改：按drug_id + warehouse双条件查询库存
            String querySql = "SELECT inventory_id, quantity FROM inventory WHERE drug_id=? AND warehouse=?";
            PreparedStatement ps1 = conn.prepareStatement(querySql);
            ps1.setString(1, drugId);
            ps1.setString(2, warehouse); // 新增：传入仓库参数
            ResultSet rs = ps1.executeQuery();

            if (!rs.next()) {
                throw new RuntimeException("药品【" + drugId + "】在【" + warehouse + "】无库存记录！");
            }
            int currentQty = rs.getInt("quantity");
            if (currentQty < quantity) {
                throw new RuntimeException(
                        "药品【" + drugId + "】在【" + warehouse + "】库存不足！当前库存：" + currentQty + "，出库数量：" + quantity);
            }

            // 2. 更新库存（递减）
            String updateSql = "UPDATE inventory SET quantity=quantity-?, last_updated=NOW() WHERE inventory_id=?";
            PreparedStatement ps2 = conn.prepareStatement(updateSql);
            ps2.setInt(1, quantity);
            ps2.setString(2, rs.getString("inventory_id"));
            ps2.executeUpdate();

            conn.commit(); // 提交事务
        } catch (SQLException e) {
            try {
                if (conn != null)
                    conn.rollback();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            e.printStackTrace();
            throw new RuntimeException("出库更新库存失败：" + e.getMessage());
        } finally {
            try {
                if (conn != null) {
                    conn.setAutoCommit(true);
                    conn.close();
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    // ========== 兼容旧调用（可选，防止其他代码报错） ==========
    // 如果有旧代码调用不带warehouse的方法，保留此重载方法（按需删除）
    public void updateInventoryInStock(String drugId, int quantity) {
        // 默认查第一个匹配的仓库（不推荐，仅兼容）
        updateInventoryInStock(drugId, quantity, "");
    }

    public void updateInventoryOutStock(String drugId, int quantity) {
        // 默认查第一个匹配的仓库（不推荐，仅兼容）
        updateInventoryOutStock(drugId, quantity, "");
    }

    // ========== 原有方法保持不变 ==========
    @Override
    public void addInventory(Inventory inventory) {
        String sql = "INSERT INTO inventory VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBUtil.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, inventory.getInventoryId());
            ps.setString(2, inventory.getDrugId());
            ps.setInt(3, inventory.getQuantity());
            ps.setString(4, inventory.getWarehouse());
            ps.setInt(5, inventory.getMinStock());
            ps.setTimestamp(6,
                    inventory.getLastUpdated() != null ? new Timestamp(inventory.getLastUpdated().getTime())
                            : new Timestamp(System.currentTimeMillis()));
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("添加库存失败：" + e.getMessage());
        }
    }

    @Override
    public Inventory getInventoryById(String inventoryId) {
        String sql = "SELECT * FROM inventory WHERE inventory_id=?";
        try (Connection conn = DBUtil.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, inventoryId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Inventory inventory = new Inventory();
                    inventory.setInventoryId(rs.getString("inventory_id"));
                    inventory.setDrugId(rs.getString("drug_id"));
                    inventory.setQuantity(rs.getInt("quantity"));
                    inventory.setWarehouse(rs.getString("warehouse"));
                    inventory.setMinStock(rs.getInt("min_stock"));
                    inventory.setLastUpdated(rs.getTimestamp("last_updated"));
                    return inventory;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("查询库存失败：" + e.getMessage());
        }
        return null;
    }

    @Override
    public List<Inventory> queryInventories(String drugId) {
        String sql;
        if (drugId == null || drugId.trim().isEmpty()) {
            sql = "SELECT * FROM inventory";
        } else {
            sql = "SELECT * FROM inventory WHERE drug_id=?";
        }
        List<Inventory> list = new ArrayList<>();
        try (Connection conn = DBUtil.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            if (drugId != null && !drugId.trim().isEmpty()) {
                ps.setString(1, drugId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Inventory inventory = new Inventory();
                    inventory.setInventoryId(rs.getString("inventory_id"));
                    inventory.setDrugId(rs.getString("drug_id"));
                    inventory.setQuantity(rs.getInt("quantity"));
                    inventory.setWarehouse(rs.getString("warehouse"));
                    inventory.setMinStock(rs.getInt("min_stock"));
                    inventory.setLastUpdated(rs.getTimestamp("last_updated"));
                    list.add(inventory);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("查询库存列表失败：" + e.getMessage());
        }
        return list;
    }

    @Override
    public void updateInventory(Inventory inventory) {
        String sql = "UPDATE inventory SET drug_id=?, quantity=?, warehouse=?, min_stock=?, last_updated=? WHERE inventory_id=?";
        try (Connection conn = DBUtil.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, inventory.getDrugId());
            ps.setInt(2, inventory.getQuantity());
            ps.setString(3, inventory.getWarehouse());
            ps.setInt(4, inventory.getMinStock());
            ps.setTimestamp(5,
                    inventory.getLastUpdated() != null ? new Timestamp(inventory.getLastUpdated().getTime())
                            : new Timestamp(System.currentTimeMillis()));
            ps.setString(6, inventory.getInventoryId());
            int rows = ps.executeUpdate();
            if (rows == 0) {
                throw new RuntimeException("修改库存失败：未找到库存ID【" + inventory.getInventoryId() + "】");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("修改库存失败：" + e.getMessage());
        }
    }

    @Override
    public void deleteInventory(String inventoryId) {
        String sql = "DELETE FROM inventory WHERE inventory_id=?";
        try (Connection conn = DBUtil.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, inventoryId);
            int rows = ps.executeUpdate();
            if (rows == 0) {
                throw new RuntimeException("删除库存失败：未找到库存ID【" + inventoryId + "】");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("删除库存失败：" + e.getMessage());
        }
    }
}