package com.drugms.view;

import com.drugms.dao.InventoryDAO;
import com.drugms.dao.StockInDAO;
import com.drugms.dao.StockOutDAO;
import com.drugms.dao.impl.InventoryDAOImpl;
import com.drugms.dao.impl.StockInDAOImpl;
import com.drugms.dao.impl.StockOutDAOImpl;
import com.drugms.model.Inventory;
import com.drugms.model.StockInRecord;
import com.drugms.model.StockOutRecord;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

public class InventoryPanel extends JPanel {
    private InventoryDAO inventoryDAO = new InventoryDAOImpl();
    private StockInDAO stockInDAO = new StockInDAOImpl();
    private StockOutDAO stockOutDAO = new StockOutDAOImpl();

    // 基础库存表单
    private JTextField inventoryIdField, drugIdField, quantityField, warehouseField, minStockField;
    // 入库表单
    private JTextField stockInIdField, stockInDrugIdField, stockInQtyField, stockInBatchField, stockInHandlerField,
            stockInNotesField;
    // 出库表单
    private JTextField stockOutIdField, stockOutDrugIdField, stockOutQtyField, stockOutPurposeField,
            stockOutRelatedIdField, stockOutHandlerField, stockOutReceiverField, stockOutNotesField;

    // 表格
    private JTable inventoryTable, stockInTable, stockOutTable;
    private DefaultTableModel inventoryTableModel, stockInTableModel, stockOutTableModel;

    public InventoryPanel() {
        setLayout(new BorderLayout());

        // ========== 顶部：分标签页（基础库存/入库/出库） ==========
        JTabbedPane topTab = new JTabbedPane();

        // 1. 基础库存管理标签
        JPanel baseInventoryPanel = new JPanel(new BorderLayout());
        // 基础库存表单
        JPanel baseFormPanel = new JPanel(new GridLayout(5, 2));
        baseFormPanel.add(new JLabel("库存ID:"));
        inventoryIdField = new JTextField();
        baseFormPanel.add(inventoryIdField);
        baseFormPanel.add(new JLabel("药物ID:"));
        drugIdField = new JTextField();
        baseFormPanel.add(drugIdField);
        baseFormPanel.add(new JLabel("库存数量:"));
        quantityField = new JTextField();
        baseFormPanel.add(quantityField);
        baseFormPanel.add(new JLabel("仓库:"));
        warehouseField = new JTextField();
        baseFormPanel.add(warehouseField);
        baseFormPanel.add(new JLabel("预警阈值:"));
        minStockField = new JTextField();
        baseFormPanel.add(minStockField);
        // 基础库存按钮
        JPanel baseBtnPanel = new JPanel();
        JButton addInventoryBtn = new JButton("添加库存");
        JButton queryInventoryBtn = new JButton("查询库存");
        JButton updateInventoryBtn = new JButton("修改库存");
        JButton deleteInventoryBtn = new JButton("删除库存");
        // 新增：清空表单按钮（和药物信息管理对齐）
        JButton clearInventoryBtn = new JButton("清空");
        baseBtnPanel.add(addInventoryBtn);
        baseBtnPanel.add(queryInventoryBtn);
        baseBtnPanel.add(updateInventoryBtn);
        baseBtnPanel.add(deleteInventoryBtn);
        baseBtnPanel.add(clearInventoryBtn);
        // 组装基础库存面板
        baseInventoryPanel.add(baseFormPanel, BorderLayout.NORTH);
        baseInventoryPanel.add(baseBtnPanel, BorderLayout.CENTER);
        topTab.addTab("基础库存管理", baseInventoryPanel);

        // 2. 入库操作标签
        JPanel stockInPanel = new JPanel(new BorderLayout());
        // 入库表单
        JPanel stockInFormPanel = new JPanel(new GridLayout(6, 2));
        stockInFormPanel.add(new JLabel("入库ID:"));
        stockInIdField = new JTextField();
        stockInFormPanel.add(stockInIdField);
        stockInFormPanel.add(new JLabel("药品ID:"));
        stockInDrugIdField = new JTextField();
        stockInFormPanel.add(stockInDrugIdField);
        stockInFormPanel.add(new JLabel("入库数量:"));
        stockInQtyField = new JTextField();
        stockInFormPanel.add(stockInQtyField);
        stockInFormPanel.add(new JLabel("批次号:"));
        stockInBatchField = new JTextField();
        stockInFormPanel.add(stockInBatchField);
        stockInFormPanel.add(new JLabel("经手人:"));
        stockInHandlerField = new JTextField();
        stockInFormPanel.add(stockInHandlerField);
        stockInFormPanel.add(new JLabel("备注:"));
        stockInNotesField = new JTextField();
        stockInFormPanel.add(stockInNotesField);
        // 入库按钮
        JPanel stockInBtnPanel = new JPanel();
        JButton doStockInBtn = new JButton("执行入库");
        JButton queryStockInBtn = new JButton("查询入库记录");
        stockInBtnPanel.add(doStockInBtn);
        stockInBtnPanel.add(queryStockInBtn);
        // 组装入库面板
        stockInPanel.add(stockInFormPanel, BorderLayout.NORTH);
        stockInPanel.add(stockInBtnPanel, BorderLayout.CENTER);
        topTab.addTab("入库操作", stockInPanel);

        // 3. 出库操作标签
        JPanel stockOutPanel = new JPanel(new BorderLayout());
        // 出库表单
        JPanel stockOutFormPanel = new JPanel(new GridLayout(8, 2));
        stockOutFormPanel.add(new JLabel("出库ID:"));
        stockOutIdField = new JTextField();
        stockOutFormPanel.add(stockOutIdField);
        stockOutFormPanel.add(new JLabel("药品ID:"));
        stockOutDrugIdField = new JTextField();
        stockOutFormPanel.add(stockOutDrugIdField);
        stockOutFormPanel.add(new JLabel("出库数量:"));
        stockOutQtyField = new JTextField();
        stockOutFormPanel.add(stockOutQtyField);
        stockOutFormPanel.add(new JLabel("出库用途:"));
        stockOutPurposeField = new JTextField();
        stockOutFormPanel.add(stockOutPurposeField);
        stockOutFormPanel.add(new JLabel("关联ID:"));
        stockOutRelatedIdField = new JTextField();
        stockOutFormPanel.add(stockOutRelatedIdField);
        stockOutFormPanel.add(new JLabel("经手人:"));
        stockOutHandlerField = new JTextField();
        stockOutFormPanel.add(stockOutHandlerField);
        stockOutFormPanel.add(new JLabel("接收人:"));
        stockOutReceiverField = new JTextField();
        stockOutFormPanel.add(stockOutReceiverField);
        stockOutFormPanel.add(new JLabel("备注:"));
        stockOutNotesField = new JTextField();
        stockOutFormPanel.add(stockOutNotesField);
        // 出库按钮
        JPanel stockOutBtnPanel = new JPanel();
        JButton doStockOutBtn = new JButton("执行出库");
        JButton queryStockOutBtn = new JButton("查询出库记录");
        stockOutBtnPanel.add(doStockOutBtn);
        stockOutBtnPanel.add(queryStockOutBtn);
        // 组装出库面板
        stockOutPanel.add(stockOutFormPanel, BorderLayout.NORTH);
        stockOutPanel.add(stockOutBtnPanel, BorderLayout.CENTER);
        topTab.addTab("出库操作", stockOutPanel);

        // ========== 中部：表格标签页（库存/入库记录/出库记录） ==========
        JTabbedPane tableTab = new JTabbedPane();
        // 库存表格
        inventoryTableModel = new DefaultTableModel(new String[] { "库存ID", "药物ID", "库存数量", "仓库", "预警阈值", "最后更新时间" }, 0);
        inventoryTable = new JTable(inventoryTableModel);
        tableTab.addTab("库存列表", new JScrollPane(inventoryTable));

        // ========== 新增：库存表格选中行自动填充表单 ==========
        inventoryTable.getSelectionModel().addListSelectionListener(e -> {
            // 仅当选中行发生变化，且有选中行时触发（避免重复触发）
            if (!e.getValueIsAdjusting() && inventoryTable.getSelectedRow() >= 0) {
                int selectedRow = inventoryTable.getSelectedRow();

                // 从表格中获取选中行的所有数据，对应填充到基础库存表单
                // 表格列顺序：0=库存ID，1=药物ID，2=库存数量，3=仓库，4=预警阈值，5=最后更新时间
                String inventoryId = (String) inventoryTableModel.getValueAt(selectedRow, 0);
                String drugId = (String) inventoryTableModel.getValueAt(selectedRow, 1);
                int quantity = (int) inventoryTableModel.getValueAt(selectedRow, 2);
                String warehouse = (String) inventoryTableModel.getValueAt(selectedRow, 3);
                int minStock = (int) inventoryTableModel.getValueAt(selectedRow, 4);

                // 填充到表单输入框
                inventoryIdField.setText(inventoryId); // 库存ID
                drugIdField.setText(drugId); // 药物ID
                quantityField.setText(String.valueOf(quantity)); // 库存数量
                warehouseField.setText(warehouse); // 仓库
                minStockField.setText(String.valueOf(minStock)); // 预警阈值
            }
        });

        // 入库记录表格
        stockInTableModel = new DefaultTableModel(new String[] { "入库ID", "药品ID", "入库数量", "批次号", "入库时间", "经手人", "备注" },
                0);
        stockInTable = new JTable(stockInTableModel);
        tableTab.addTab("入库记录", new JScrollPane(stockInTable));
        // 出库记录表格
        stockOutTableModel = new DefaultTableModel(
                new String[] { "出库ID", "药品ID", "出库数量", "用途", "关联ID", "出库时间", "经手人", "接收人", "备注" }, 0);
        stockOutTable = new JTable(stockOutTableModel);
        tableTab.addTab("出库记录", new JScrollPane(stockOutTable));

        // ========== 组装整体面板 ==========
        add(topTab, BorderLayout.NORTH);
        add(tableTab, BorderLayout.CENTER);

        // ========== 事件绑定 ==========
        // 1. 基础库存：添加
        addInventoryBtn.addActionListener(e -> {
            try {
                Inventory inventory = new Inventory();
                inventory.setInventoryId(inventoryIdField.getText().trim());
                inventory.setDrugId(drugIdField.getText().trim());
                inventory.setQuantity(Integer.parseInt(quantityField.getText().trim()));
                inventory.setWarehouse(warehouseField.getText().trim());
                inventory.setMinStock(Integer.parseInt(minStockField.getText().trim()));
                inventory.setLastUpdated(new Date());
                inventoryDAO.addInventory(inventory);
                JOptionPane.showMessageDialog(this, "添加库存成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
                loadInventoryTable(); // 刷新库存表
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "添加失败：" + ex.getMessage(), "失败", JOptionPane.ERROR_MESSAGE);
            }
        });

        // 2. 基础库存：查询
        queryInventoryBtn.addActionListener(e -> {
            String drugId = JOptionPane.showInputDialog(this, "请输入药品ID（空则查所有）：", "查询库存", JOptionPane.QUESTION_MESSAGE);
            if (drugId == null)
                return;
            List<Inventory> list = inventoryDAO.queryInventories(drugId);
            updateInventoryTable(list);
        });

        // 3. 基础库存：修改
        updateInventoryBtn.addActionListener(e -> {
            int row = inventoryTable.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "请先选中要修改的库存行！", "提示", JOptionPane.WARNING_MESSAGE);
                return;
            }
            try {
                Inventory inventory = new Inventory();
                inventory.setInventoryId(inventoryIdField.getText().trim());
                inventory.setDrugId(drugIdField.getText().trim());
                inventory.setQuantity(Integer.parseInt(quantityField.getText().trim()));
                inventory.setWarehouse(warehouseField.getText().trim());
                inventory.setMinStock(Integer.parseInt(minStockField.getText().trim()));
                inventory.setLastUpdated(new Date());
                inventoryDAO.updateInventory(inventory);
                JOptionPane.showMessageDialog(this, "修改库存成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
                loadInventoryTable();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "修改失败：" + ex.getMessage(), "失败", JOptionPane.ERROR_MESSAGE);
            }
        });

        // 4. 基础库存：删除
        deleteInventoryBtn.addActionListener(e -> {
            int row = inventoryTable.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "请先选中要删除的库存行！", "提示", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String inventoryId = (String) inventoryTableModel.getValueAt(row, 0);
            int confirm = JOptionPane.showConfirmDialog(this, "确定删除库存ID【" + inventoryId + "】吗？", "确认删除",
                    JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                try {
                    inventoryDAO.deleteInventory(inventoryId);
                    JOptionPane.showMessageDialog(this, "删除库存成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
                    loadInventoryTable();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "删除失败：" + ex.getMessage(), "失败", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        // 新增：基础库存清空按钮事件
        clearInventoryBtn.addActionListener(e -> {
            inventoryIdField.setText("");
            drugIdField.setText("");
            quantityField.setText("");
            warehouseField.setText("");
            minStockField.setText("");
        });

        // 5. 入库：执行入库（核心修改：添加仓库输入，调用带warehouse的DAO方法）
        doStockInBtn.addActionListener(e -> {
            try {
                // 数据校验
                String stockInId = stockInIdField.getText().trim();
                String drugId = stockInDrugIdField.getText().trim();
                int qty = Integer.parseInt(stockInQtyField.getText().trim());
                String batch = stockInBatchField.getText().trim();
                String handler = stockInHandlerField.getText().trim();
                String notes = stockInNotesField.getText().trim();

                if (stockInId.isEmpty() || drugId.isEmpty() || qty <= 0 || handler.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "入库ID、药品ID、入库数量（>0）、经手人不能为空！", "提示",
                            JOptionPane.WARNING_MESSAGE);
                    return;
                }

                // 新增：获取入库仓库（必须和基础库存的仓库一致）
                String warehouse = JOptionPane.showInputDialog(this,
                        "请输入入库仓库（如：四号仓库）：", "选择入库仓库", JOptionPane.QUESTION_MESSAGE);
                if (warehouse == null || warehouse.trim().isEmpty()) {
                    JOptionPane.showMessageDialog(this, "入库仓库不能为空！", "提示", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                warehouse = warehouse.trim();

                // 1. 添加入库记录
                StockInRecord record = new StockInRecord(stockInId, drugId, qty, batch, new Date(), handler, notes);
                stockInDAO.addStockInRecord(record);

                // 2. 更新库存（核心修改：调用带warehouse参数的方法）
                ((InventoryDAOImpl) inventoryDAO).updateInventoryInStock(drugId, qty, warehouse);

                JOptionPane.showMessageDialog(this, "入库成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
                loadInventoryTable(); // 刷新库存
                loadStockInTable(""); // 刷新入库记录
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "入库数量必须是整数！", "失败", JOptionPane.ERROR_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "入库失败：" + ex.getMessage(), "失败", JOptionPane.ERROR_MESSAGE);
            }
        });

        // 6. 入库：查询入库记录
        queryStockInBtn.addActionListener(e -> {
            String drugId = JOptionPane.showInputDialog(this, "请输入药品ID（空则查所有）：", "查询入库记录",
                    JOptionPane.QUESTION_MESSAGE);
            if (drugId == null)
                return;
            List<StockInRecord> list = stockInDAO.queryStockInRecords(drugId);
            updateStockInTable(list);
        });

        // 7. 出库：执行出库（核心修改：添加仓库输入，调用带warehouse的DAO方法）
        doStockOutBtn.addActionListener(e -> {
            try {
                // 数据校验
                String stockOutId = stockOutIdField.getText().trim();
                String drugId = stockOutDrugIdField.getText().trim();
                int qty = Integer.parseInt(stockOutQtyField.getText().trim());
                String purpose = stockOutPurposeField.getText().trim();
                String handler = stockOutHandlerField.getText().trim();
                String receiver = stockOutReceiverField.getText().trim();

                if (stockOutId.isEmpty() || drugId.isEmpty() || qty <= 0 || purpose.isEmpty() || handler.isEmpty()
                        || receiver.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "出库ID、药品ID、出库数量（>0）、用途、经手人、接收人不能为空！", "提示",
                            JOptionPane.WARNING_MESSAGE);
                    return;
                }

                // 新增：获取出库仓库（必须和基础库存的仓库一致）
                String warehouse = JOptionPane.showInputDialog(this,
                        "请输入出库仓库（如：四号仓库）：", "选择出库仓库", JOptionPane.QUESTION_MESSAGE);
                if (warehouse == null || warehouse.trim().isEmpty()) {
                    JOptionPane.showMessageDialog(this, "出库仓库不能为空！", "提示", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                warehouse = warehouse.trim();

                // 1. 添加出库记录
                StockOutRecord record = new StockOutRecord(stockOutId, drugId, qty, purpose,
                        stockOutRelatedIdField.getText().trim(), new Date(), handler, receiver,
                        stockOutNotesField.getText().trim());
                stockOutDAO.addStockOutRecord(record);

                // 2. 更新库存（核心修改：调用带warehouse参数的方法，校验库存是否足够）
                ((InventoryDAOImpl) inventoryDAO).updateInventoryOutStock(drugId, qty, warehouse);

                JOptionPane.showMessageDialog(this, "出库成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
                loadInventoryTable(); // 刷新库存
                loadStockOutTable(""); // 刷新出库记录
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "出库数量必须是整数！", "失败", JOptionPane.ERROR_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "出库失败：" + ex.getMessage(), "失败", JOptionPane.ERROR_MESSAGE);
            }
        });

        // 8. 出库：查询出库记录
        queryStockOutBtn.addActionListener(e -> {
            String drugId = JOptionPane.showInputDialog(this, "请输入药品ID（空则查所有）：", "查询出库记录",
                    JOptionPane.QUESTION_MESSAGE);
            if (drugId == null)
                return;
            List<StockOutRecord> list = stockOutDAO.queryStockOutRecords(drugId);
            updateStockOutTable(list);
        });

        // 初始化加载表格
        loadInventoryTable();
        loadStockInTable("");
        loadStockOutTable("");
    }

    // 加载库存表格（带预警）
    private void loadInventoryTable() {
        List<Inventory> list = inventoryDAO.queryInventories("");
        updateInventoryTable(list);
    }

    // 更新库存表格（标红低库存+弹窗预警）
    private void updateInventoryTable(List<Inventory> list) {
        inventoryTableModel.setRowCount(0);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        StringBuilder warnMsg = new StringBuilder("⚠️ 低库存预警：\n");
        boolean hasWarn = false;

        for (Inventory inventory : list) {
            inventoryTableModel.addRow(new Object[] {
                    inventory.getInventoryId(),
                    inventory.getDrugId(),
                    inventory.getQuantity(),
                    inventory.getWarehouse(),
                    inventory.getMinStock(),
                    inventory.getLastUpdated() != null ? sdf.format(inventory.getLastUpdated()) : ""
            });

            // 低库存判断
            if (inventory.getQuantity() < inventory.getMinStock()) {
                warnMsg.append("库存ID：").append(inventory.getInventoryId())
                        .append("（药品ID：").append(inventory.getDrugId()).append("）")
                        .append(" 当前库存：").append(inventory.getQuantity())
                        .append("，预警阈值：").append(inventory.getMinStock()).append("\n");
                hasWarn = true;
            }
        }

        // 预警弹窗
        if (hasWarn) {
            JOptionPane.showMessageDialog(this, warnMsg.toString(), "低库存预警", JOptionPane.WARNING_MESSAGE);
        }

        // 低库存行标红
        inventoryTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                    boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                int quantity = (int) inventoryTableModel.getValueAt(row, 2);
                int minStock = (int) inventoryTableModel.getValueAt(row, 4);
                c.setBackground(quantity < minStock ? Color.PINK
                        : (isSelected ? table.getSelectionBackground() : table.getBackground()));
                return c;
            }
        });
    }

    // 加载入库记录表格
    private void loadStockInTable(String drugId) {
        List<StockInRecord> list = stockInDAO.queryStockInRecords(drugId);
        updateStockInTable(list);
    }

    // 更新入库记录表格
    private void updateStockInTable(List<StockInRecord> list) {
        stockInTableModel.setRowCount(0);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        for (StockInRecord record : list) {
            stockInTableModel.addRow(new Object[] {
                    record.getStockInId(),
                    record.getDrugId(),
                    record.getQuantity(),
                    record.getBatchNumber(),
                    sdf.format(record.getStockInDate()),
                    record.getHandler(),
                    record.getNotes()
            });
        }
    }

    // 加载出库记录表格
    private void loadStockOutTable(String drugId) {
        List<StockOutRecord> list = stockOutDAO.queryStockOutRecords(drugId);
        updateStockOutTable(list);
    }

    // 更新出库记录表格
    private void updateStockOutTable(List<StockOutRecord> list) {
        stockOutTableModel.setRowCount(0);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        for (StockOutRecord record : list) {
            stockOutTableModel.addRow(new Object[] {
                    record.getStockOutId(),
                    record.getDrugId(),
                    record.getQuantity(),
                    record.getPurpose(),
                    record.getRelatedId(),
                    sdf.format(record.getStockOutDate()),
                    record.getHandler(),
                    record.getReceiver(),
                    record.getNotes()
            });
        }
    }
}