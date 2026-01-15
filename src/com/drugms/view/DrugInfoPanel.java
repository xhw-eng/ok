package com.drugms.view;

import com.drugms.controller.DrugController;
import com.drugms.model.Drug;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.List;

public class DrugInfoPanel extends JPanel {
    private DrugController controller = new DrugController();
    private JTextField drugIdField, drugNameField, specificationField, dosageFormField, manufacturerField,
            batchNumberField, expiryDateField, projectIdField, descriptionField;
    private JTable table;
    private DefaultTableModel tableModel;
    private SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

    public DrugInfoPanel() {
        setLayout(new BorderLayout());

        // 表单面板（9行2列）
        JPanel formPanel = new JPanel(new GridLayout(9, 2));
        formPanel.add(new JLabel("药品ID:"));
        drugIdField = new JTextField();
        formPanel.add(drugIdField);

        formPanel.add(new JLabel("药品名称:"));
        drugNameField = new JTextField();
        formPanel.add(drugNameField);

        formPanel.add(new JLabel("规格:"));
        specificationField = new JTextField();
        formPanel.add(specificationField);

        formPanel.add(new JLabel("剂型:"));
        dosageFormField = new JTextField();
        formPanel.add(dosageFormField);

        formPanel.add(new JLabel("生产厂家:"));
        manufacturerField = new JTextField();
        formPanel.add(manufacturerField);

        formPanel.add(new JLabel("批次号:"));
        batchNumberField = new JTextField();
        formPanel.add(batchNumberField);

        formPanel.add(new JLabel("有效期（yyyy-MM-dd）:"));
        expiryDateField = new JTextField();
        formPanel.add(expiryDateField);

        formPanel.add(new JLabel("项目ID:"));
        projectIdField = new JTextField();
        formPanel.add(projectIdField);

        formPanel.add(new JLabel("描述:"));
        descriptionField = new JTextField();
        formPanel.add(descriptionField);

        // 按钮面板（包含刷新按钮）
        JPanel btnPanel = new JPanel();
        JButton addBtn = new JButton("添加");
        JButton queryBtn = new JButton("查询");
        JButton updateBtn = new JButton("修改");
        JButton deleteBtn = new JButton("删除");
        JButton clearBtn = new JButton("清空表单");
        JButton refreshBtn = new JButton("刷新"); // 刷新按钮
        btnPanel.add(addBtn);
        btnPanel.add(queryBtn);
        btnPanel.add(updateBtn);
        btnPanel.add(deleteBtn);
        btnPanel.add(clearBtn);
        btnPanel.add(refreshBtn);

        // 表格（包含状态列，显示所有数据）
        tableModel = new DefaultTableModel(
                new String[] { "药品ID", "名称", "规格", "剂型", "厂家", "批次号", "有效期", "项目ID", "描述", "状态" },
                0);
        table = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(table);

        // 组装面板
        add(formPanel, BorderLayout.NORTH);
        add(btnPanel, BorderLayout.CENTER);
        add(scrollPane, BorderLayout.SOUTH);

        // 选中表格行，自动填充表单
        table.getSelectionModel().addListSelectionListener(e -> {
            int selectedRow = table.getSelectedRow();
            if (selectedRow >= 0) {
                drugIdField.setText((String) tableModel.getValueAt(selectedRow, 0));
                drugNameField.setText((String) tableModel.getValueAt(selectedRow, 1));
                specificationField.setText((String) tableModel.getValueAt(selectedRow, 2));
                dosageFormField.setText((String) tableModel.getValueAt(selectedRow, 3));
                manufacturerField.setText((String) tableModel.getValueAt(selectedRow, 4));
                batchNumberField.setText((String) tableModel.getValueAt(selectedRow, 5));
                expiryDateField.setText((String) tableModel.getValueAt(selectedRow, 6));
                projectIdField.setText((String) tableModel.getValueAt(selectedRow, 7));
                descriptionField.setText((String) tableModel.getValueAt(selectedRow, 8));
                // 读取状态列（无需显示，仅记录）
                String status = (String) tableModel.getValueAt(selectedRow, 9);
            }
        });

        // 新增按钮事件（带数据校验+精准提示）
        addBtn.addActionListener(e -> {
            try {
                // 数据校验
                String drugId = drugIdField.getText().trim();
                if (drugId.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "药品ID不能为空！", "提示", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                String drugName = drugNameField.getText().trim();
                if (drugName.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "药品名称不能为空！", "提示", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                String batchNumber = batchNumberField.getText().trim();
                if (batchNumber.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "批次号不能为空！", "提示", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                String expiryDate = expiryDateField.getText().trim();
                if (expiryDate.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "有效期不能为空！", "提示", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                if (!expiryDate.matches("\\d{4}-\\d{2}-\\d{2}")) {
                    JOptionPane.showMessageDialog(this, "有效期格式错误！请输入 yyyy-MM-dd", "提示", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                // 封装药品数据
                Drug drug = new Drug();
                drug.setDrugId(drugId);
                drug.setDrugName(drugName);
                drug.setSpecification(specificationField.getText());
                drug.setDosageForm(dosageFormField.getText());
                drug.setManufacturer(manufacturerField.getText());
                drug.setBatchNumber(batchNumber);
                drug.setExpiryDate(java.sql.Date.valueOf(expiryDate));
                drug.setProjectId(projectIdField.getText());
                drug.setDescription(descriptionField.getText());
                drug.setDeleted(false); // is_deleted=0

                // 执行新增
                controller.addDrug(drug);
                JOptionPane.showMessageDialog(this, "药品【" + drugId + "】添加成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
                loadTable(); // 刷新表格
                clearForm(); // 清空表单
            } catch (RuntimeException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "添加失败", JOptionPane.ERROR_MESSAGE);
            }
        });

        // 查询按钮事件
        queryBtn.addActionListener(e -> {
            String keyword = JOptionPane.showInputDialog(this, "请输入药品ID/名称", "查询", JOptionPane.QUESTION_MESSAGE);
            if (keyword != null) {
                try {
                    List<Drug> list = controller.queryDrugs(keyword);
                    updateTable(list);
                } catch (RuntimeException ex) {
                    JOptionPane.showMessageDialog(this, ex.getMessage(), "查询失败", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        // 修改按钮事件（带精准提示）
        updateBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "请先选中要修改的药品！", "提示", JOptionPane.WARNING_MESSAGE);
                return;
            }

            try {
                // 数据校验
                String drugId = drugIdField.getText().trim();
                String drugName = drugNameField.getText().trim();
                if (drugName.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "药品名称不能为空！", "提示", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                String batchNumber = batchNumberField.getText().trim();
                if (batchNumber.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "批次号不能为空！", "提示", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                String expiryDate = expiryDateField.getText().trim();
                if (expiryDate.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "有效期不能为空！", "提示", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                if (!expiryDate.matches("\\d{4}-\\d{2}-\\d{2}")) {
                    JOptionPane.showMessageDialog(this, "有效期格式错误！请输入 yyyy-MM-dd", "提示", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                // 封装修改数据
                Drug drug = new Drug();
                drug.setDrugId(drugId);
                drug.setDrugName(drugName);
                drug.setSpecification(specificationField.getText());
                drug.setDosageForm(dosageFormField.getText());
                drug.setManufacturer(manufacturerField.getText());
                drug.setBatchNumber(batchNumber);
                drug.setExpiryDate(java.sql.Date.valueOf(expiryDate));
                drug.setProjectId(projectIdField.getText());
                drug.setDescription(descriptionField.getText());
                drug.setDeleted(false);

                // 执行修改
                controller.updateDrug(drug);
                JOptionPane.showMessageDialog(this, "药品【" + drugId + "】修改成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
                loadTable(); // 刷新表格
                clearForm(); // 清空表单
            } catch (RuntimeException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "修改失败", JOptionPane.ERROR_MESSAGE);
            }
        });

        // 删除按钮事件（精准的成功/失败提示）
        deleteBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "请先选中要删除的药品！", "提示", JOptionPane.WARNING_MESSAGE);
                return;
            }

            String drugId = (String) tableModel.getValueAt(row, 0);
            int confirm = JOptionPane.showConfirmDialog(this, "确定要删除药品 " + drugId + " 吗？", "确认删除",
                    JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                try {
                    controller.deleteDrug(drugId);
                    JOptionPane.showMessageDialog(this, "药品【" + drugId + "】删除成功！", "成功",
                            JOptionPane.INFORMATION_MESSAGE);
                    loadTable(); // 刷新表格
                    clearForm(); // 清空表单
                } catch (RuntimeException ex) {
                    JOptionPane.showMessageDialog(this, ex.getMessage(), "删除失败", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        // 清空表单按钮事件
        clearBtn.addActionListener(e -> {
            clearForm();
        });

        // 刷新按钮事件
        refreshBtn.addActionListener(e -> {
            try {
                loadTable();
                JOptionPane.showMessageDialog(this, "数据已刷新！", "成功", JOptionPane.INFORMATION_MESSAGE);
            } catch (RuntimeException ex) {
                JOptionPane.showMessageDialog(this, "刷新失败：" + ex.getMessage(), "失败", JOptionPane.ERROR_MESSAGE);
            }
        });

        // 初始化加载表格
        loadTable();
    }

    // 加载表格数据（从数据库读取最新数据）
    private void loadTable() {
        List<Drug> list = controller.queryDrugs("");
        updateTable(list);
    }

    // 更新表格数据（包含状态列）
    private void updateTable(List<Drug> list) {
        tableModel.setRowCount(0); // 清空原有数据
        for (Drug drug : list) {
            // 显示状态：已删除/正常
            String status = drug.isDeleted() ? "已删除" : "正常";
            tableModel.addRow(new Object[] {
                    drug.getDrugId(),
                    drug.getDrugName(),
                    drug.getSpecification(),
                    drug.getDosageForm(),
                    drug.getManufacturer(),
                    drug.getBatchNumber(),
                    drug.getExpiryDate() != null ? sdf.format(drug.getExpiryDate()) : "",
                    drug.getProjectId(),
                    drug.getDescription(),
                    status
            });
        }
    }

    // 清空表单+取消表格选中
    private void clearForm() {
        drugIdField.setText("");
        drugNameField.setText("");
        specificationField.setText("");
        dosageFormField.setText("");
        manufacturerField.setText("");
        batchNumberField.setText("");
        expiryDateField.setText("");
        projectIdField.setText("");
        descriptionField.setText("");
        table.clearSelection();
    }
}