package com.drugms.view;

import com.drugms.controller.MedicationRecordController;
import com.drugms.model.MedicationRecord;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

public class MedicationRecordPanel extends JPanel {
    private MedicationRecordController controller = new MedicationRecordController();

    // 表单字段
    private JTextField recordIdField, distributionIdField, dosageField, batchNumberField, operatorField, reactionField;
    private JSpinner takeDateSpinner;

    // 查询字段（优化标签文字，明确结束日期含义）
    private JTextField queryDistIdField, queryDrugIdField, queryStartDateField, queryEndDateField;

    // 表格
    private JTable table;
    private DefaultTableModel tableModel;

    public MedicationRecordPanel() {
        setLayout(new BorderLayout());

        // ========== 顶部：表单+按钮 ==========
        JPanel formPanel = new JPanel(new GridLayout(4, 4, 5, 5));
        // 第一行
        formPanel.add(new JLabel("记录ID："));
        recordIdField = new JTextField(10);
        formPanel.add(recordIdField);
        formPanel.add(new JLabel("分配ID："));
        distributionIdField = new JTextField(10);
        formPanel.add(distributionIdField);
        // 第二行
        formPanel.add(new JLabel("用药时间："));
        takeDateSpinner = new JSpinner(new SpinnerDateModel());
        takeDateSpinner.setEditor(new JSpinner.DateEditor(takeDateSpinner, "yyyy-MM-dd HH:mm:ss"));
        formPanel.add(takeDateSpinner);
        formPanel.add(new JLabel("用药剂量："));
        dosageField = new JTextField(10);
        formPanel.add(dosageField);
        // 第三行
        formPanel.add(new JLabel("批次号："));
        batchNumberField = new JTextField(10);
        formPanel.add(batchNumberField);
        formPanel.add(new JLabel("操作人员："));
        operatorField = new JTextField(10);
        formPanel.add(operatorField);
        // 第四行
        formPanel.add(new JLabel("不良反应："));
        reactionField = new JTextField(10);
        formPanel.add(reactionField);
        formPanel.add(new JLabel("")); // 占位
        formPanel.add(new JLabel("")); // 占位

        // 按钮面板（已移除删除按钮）
        JPanel btnPanel = new JPanel();
        JButton addBtn = new JButton("添加");
        JButton updateBtn = new JButton("修改");
        JButton clearBtn = new JButton("清空");
        JButton complianceBtn = new JButton("计算依从性");
        btnPanel.add(addBtn);
        btnPanel.add(updateBtn);
        btnPanel.add(clearBtn);
        btnPanel.add(complianceBtn); // 仅保留添加、修改、清空、计算依从性，删除按钮已移除

        // 表单+按钮组装
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(formPanel, BorderLayout.NORTH);
        topPanel.add(btnPanel, BorderLayout.CENTER);
        add(topPanel, BorderLayout.NORTH);

        // ========== 中部：查询面板（核心优化：修改标签文字，明确结束日期含义） ==========
        JPanel queryPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        queryPanel.add(new JLabel("分配ID："));
        queryDistIdField = new JTextField(10);
        queryPanel.add(queryDistIdField);
        queryPanel.add(new JLabel("药品ID："));
        queryDrugIdField = new JTextField(10);
        queryPanel.add(queryDrugIdField);
        // 优化标签：明确是“用药开始日期”
        queryPanel.add(new JLabel("用药开始日期（yyyy-MM-dd）："));
        queryStartDateField = new JTextField(12);
        queryPanel.add(queryStartDateField);
        // 优化标签：明确是“用药结束日期”（单次用药直接用用药时间）
        queryPanel.add(new JLabel("用药结束日期（yyyy-MM-dd）："));
        queryEndDateField = new JTextField(12);
        queryPanel.add(queryEndDateField);
        JButton queryBtn = new JButton("多条件查询");
        queryPanel.add(queryBtn);
        add(queryPanel, BorderLayout.CENTER);

        // ========== 底部：表格 ==========
        tableModel = new DefaultTableModel(
                new String[] { "记录ID", "分配ID", "用药时间", "用药剂量", "批次号", "操作人员", "不良反应" }, 0);
        table = new JTable(tableModel);
        add(new JScrollPane(table), BorderLayout.SOUTH);

        // ========== 事件绑定 ==========
        // 添加
        addBtn.addActionListener(e -> {
            try {
                // 优化数字字段校验
                String dosageStr = dosageField.getText().trim();
                if (dosageStr.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "用药剂量不能为空！", "提示", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                double dosage;
                try {
                    dosage = Double.parseDouble(dosageStr);
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this, "用药剂量必须是纯数字（不能有空格或字母）！", "错误", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                MedicationRecord record = new MedicationRecord();
                record.setRecordId(recordIdField.getText().trim());
                record.setDistributionId(distributionIdField.getText().trim());
                record.setTakeDate((Date) takeDateSpinner.getValue());
                record.setDosage(dosage);
                record.setBatchNumber(batchNumberField.getText().trim());
                record.setOperator(operatorField.getText().trim());
                record.setReaction(reactionField.getText().trim());

                // 校验核心字段
                if (record.getRecordId().isEmpty() || record.getDistributionId().isEmpty()
                        || record.getOperator().isEmpty()) {
                    JOptionPane.showMessageDialog(this, "记录ID、分配ID、操作人员不能为空！", "提示", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                if (record.getDosage() <= 0) {
                    JOptionPane.showMessageDialog(this, "用药剂量必须大于0！", "提示", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                controller.addMedicationRecord(record);
                JOptionPane.showMessageDialog(this, "添加成功！");
                loadTable();
                clearForm();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "添加失败：" + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            }
        });

        // 修改（核心修复：优化数字字段校验和解析）
        updateBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "请选中要修改的行！", "提示", JOptionPane.WARNING_MESSAGE);
                return;
            }
            try {
                // 1. 校验并解析用药剂量（去除空格，单独捕获异常，明确提示）
                String dosageStr = dosageField.getText().trim();
                if (dosageStr.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "用药剂量不能为空！", "提示", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                double dosage;
                try {
                    dosage = Double.parseDouble(dosageStr);
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this, "用药剂量必须是纯数字（不能有空格或字母）！", "错误", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                // 2. 封装数据
                MedicationRecord record = new MedicationRecord();
                record.setRecordId(recordIdField.getText().trim());
                record.setDistributionId(distributionIdField.getText().trim());
                record.setTakeDate((Date) takeDateSpinner.getValue());
                record.setDosage(dosage);
                record.setBatchNumber(batchNumberField.getText().trim());
                record.setOperator(operatorField.getText().trim());
                record.setReaction(reactionField.getText().trim());

                // 3. 校验核心字段
                if (record.getRecordId().isEmpty() || record.getDistributionId().isEmpty()
                        || record.getOperator().isEmpty()) {
                    JOptionPane.showMessageDialog(this, "记录ID、分配ID、操作人员不能为空！", "提示", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                if (record.getDosage() <= 0) {
                    JOptionPane.showMessageDialog(this, "用药剂量必须大于0！", "提示", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                // 4. 执行修改
                controller.updateMedicationRecord(record);
                JOptionPane.showMessageDialog(this, "修改成功！");
                loadTable();
                clearForm();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "修改失败：" + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            }
        });

        // 清空
        clearBtn.addActionListener(e -> clearForm());

        // 计算依从性
        complianceBtn.addActionListener(e -> {
            String distributionId = JOptionPane.showInputDialog(this, "请输入分配ID：");
            if (distributionId == null || distributionId.trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "分配ID不能为空！", "提示", JOptionPane.WARNING_MESSAGE);
                return;
            }
            try {
                double compliance = controller.calculateCompliance(distributionId.trim());
                JOptionPane.showMessageDialog(this, "用药依从性：" + String.format("%.2f", compliance) + "%", "结果",
                        JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "计算失败：" + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            }
        });

        // 表格选中行填充表单（修复：数字字段去除空格）
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0) {
                int row = table.getSelectedRow();
                // 填充普通字段（去除空格）
                recordIdField.setText(((String) tableModel.getValueAt(row, 0)).trim());
                distributionIdField.setText(((String) tableModel.getValueAt(row, 1)).trim());
                batchNumberField.setText(((String) tableModel.getValueAt(row, 4)).trim());
                operatorField.setText(((String) tableModel.getValueAt(row, 5)).trim());
                reactionField.setText(((String) tableModel.getValueAt(row, 6)).trim());

                // 填充数字字段（去除空格，确保纯数字字符串）
                dosageField.setText(String.valueOf(tableModel.getValueAt(row, 3)).trim());

                // 日期格式化
                try {
                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                    Date date = sdf.parse((String) tableModel.getValueAt(row, 2));
                    takeDateSpinner.setValue(date);
                } catch (Exception ex) {
                    takeDateSpinner.setValue(new Date());
                }
            }
        });

        // 多条件查询（支持用药结束日期筛选）
        queryBtn.addActionListener(e -> {
            String distId = queryDistIdField.getText().trim();
            String drugId = queryDrugIdField.getText().trim();
            String startDate = queryStartDateField.getText().trim();
            String endDate = queryEndDateField.getText().trim();
            try {
                List<MedicationRecord> list = controller.queryMedicationRecordsByMultiCondition(
                        distId, drugId, startDate, endDate);
                updateTable(list);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "查询失败：" + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            }
        });

        // 初始化加载
        loadTable();
    }

    // 加载表格
    private void loadTable() {
        List<MedicationRecord> list = controller.queryMedicationRecords("");
        updateTable(list);
    }

    // 更新表格
    private void updateTable(List<MedicationRecord> list) {
        tableModel.setRowCount(0);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        for (MedicationRecord record : list) {
            tableModel.addRow(new Object[] {
                    record.getRecordId(),
                    record.getDistributionId(),
                    record.getTakeDate() != null ? sdf.format(record.getTakeDate()) : "",
                    record.getDosage(),
                    record.getBatchNumber() != null ? record.getBatchNumber() : "",
                    record.getOperator() != null ? record.getOperator() : "",
                    record.getReaction() != null ? record.getReaction() : ""
            });
        }
    }

    // 清空表单
    private void clearForm() {
        recordIdField.setText("");
        distributionIdField.setText("");
        dosageField.setText("");
        batchNumberField.setText("");
        operatorField.setText("");
        reactionField.setText("");
        takeDateSpinner.setValue(new Date());
    }
}