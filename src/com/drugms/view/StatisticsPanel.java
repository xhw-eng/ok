package com.drugms.view;

import com.drugms.controller.StatisticsController;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.Map;

public class StatisticsPanel extends JPanel {
    private StatisticsController controller = new StatisticsController();

    // 统计表格（删除低库存表格定义）
    private JTable distCountTable; // 药品分配次数表格
    private JTable medTotalTable; // 药品用药总量表格

    public StatisticsPanel() {
        // 整体布局：BorderLayout
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // 1. 顶部：刷新按钮 + 库存总量展示
        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        // 刷新按钮
        JButton refreshBtn = new JButton("刷新统计数据");
        topPanel.add(refreshBtn, BorderLayout.WEST);
        // 库存总量
        int totalInventory = controller.getInventoryTotal();
        JLabel inventoryTotalLabel = new JLabel("所有药品库存总量：" + totalInventory + " 单位");
        inventoryTotalLabel.setFont(new Font("微软雅黑", Font.BOLD, 14));
        topPanel.add(inventoryTotalLabel, BorderLayout.CENTER);
        add(topPanel, BorderLayout.NORTH);

        // 2. 中部：核心统计表格（仅保留2个标签页，删除低库存预警）
        JTabbedPane tabPane = new JTabbedPane();

        // 2.1 药品分配次数统计
        JPanel distPanel = new JPanel(new BorderLayout());
        distPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        distCountTable = new JTable(new DefaultTableModel(new String[] { "药品ID", "分配次数" }, 0));
        distPanel.add(new JLabel("各药品分配次数统计"), BorderLayout.NORTH);
        distPanel.add(new JScrollPane(distCountTable), BorderLayout.CENTER);
        tabPane.addTab("分配次数统计", distPanel);

        // 2.2 药品用药总量统计
        JPanel medPanel = new JPanel(new BorderLayout());
        medPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        medTotalTable = new JTable(new DefaultTableModel(new String[] { "药品ID", "总用药量" }, 0));
        medPanel.add(new JLabel("各药品用药总量统计"), BorderLayout.NORTH);
        medPanel.add(new JScrollPane(medTotalTable), BorderLayout.CENTER);
        tabPane.addTab("用药总量统计", medPanel);

        add(tabPane, BorderLayout.CENTER);

        // 3. 绑定刷新按钮事件
        refreshBtn.addActionListener(e -> refreshAllData());

        // 初始化加载数据
        refreshAllData();
    }

    // 刷新所有统计数据（删除低库存数据加载）
    private void refreshAllData() {
        try {
            // 1. 更新库存总量
            int totalInventory = controller.getInventoryTotal();
            ((JLabel) ((JPanel) getComponent(0)).getComponent(1)).setText("所有药品库存总量：" + totalInventory + " 单位");

            // 2. 更新药品分配次数表格
            loadDistCountData();

            // 3. 更新药品用药总量表格
            loadMedTotalData();

            JOptionPane.showMessageDialog(this, "统计数据刷新成功！", "提示", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "刷新失败：" + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    // 加载药品分配次数数据
    private void loadDistCountData() {
        DefaultTableModel model = (DefaultTableModel) distCountTable.getModel();
        model.setRowCount(0); // 清空表格
        Map<String, Integer> data = controller.getDistributionCountByDrug();
        for (Map.Entry<String, Integer> entry : data.entrySet()) {
            model.addRow(new Object[] { entry.getKey(), entry.getValue() });
        }
    }

    // 加载药品用药总量数据
    private void loadMedTotalData() {
        DefaultTableModel model = (DefaultTableModel) medTotalTable.getModel();
        model.setRowCount(0);
        Map<String, Double> data = controller.getMedicationTotalByDrug();
        for (Map.Entry<String, Double> entry : data.entrySet()) {
            model.addRow(new Object[] { entry.getKey(), String.format("%.2f", entry.getValue()) });
        }
    }

    // 测试用（单独运行统计面板）
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("试验药物管理系统 - 统计分析");
            frame.add(new StatisticsPanel());
            frame.setSize(600, 500);
            frame.setLocationRelativeTo(null);
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setVisible(true);
        });
    }
}