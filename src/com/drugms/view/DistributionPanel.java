package com.drugms.view;

import com.drugms.controller.DistributionController;
import com.drugms.model.Distribution;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

public class DistributionPanel extends JPanel {
    private DistributionController controller = new DistributionController();

    // 表单字段
    private JTextField distIdField, drugIdField, subjectIdField, quantityField, planDosageField,
            planFreqField, planDurationField, researcherIdField, notesField;
    private JSpinner distributeDateSpinner;

    // 查询字段（优化标签文字，明确结束日期含义）
    private JTextField querySubjectIdField, queryDrugIdField, queryStartDateField, queryEndDateField;

    // 表格
    private JTable table;
    private DefaultTableModel tableModel;

    public DistributionPanel() {
        setLayout(new BorderLayout());

        // ========== 顶部：表单+按钮 ==========
        JPanel formPanel = new JPanel(new GridLayout(5, 4, 5, 5));
        // 第一行
        formPanel.add(new JLabel("分配ID："));
        distIdField = new JTextField(10);
        formPanel.add(distIdField);
        formPanel.add(new JLabel("药品ID："));
        drugIdField = new JTextField(10);
        formPanel.add(drugIdField);
        // 第二行
        formPanel.add(new JLabel("受试者ID："));
        subjectIdField = new JTextField(10);
        formPanel.add(subjectIdField);
        formPanel.add(new JLabel("分配数量："));
        quantityField = new JTextField(10);
        formPanel.add(quantityField);
        // 第三行
        formPanel.add(new JLabel("计划剂量："));
        planDosageField = new JTextField(10);
        formPanel.add(planDosageField);
        formPanel.add(new JLabel("计划频次："));
        planFreqField = new JTextField(10);
        formPanel.add(planFreqField);
        // 第四行
        formPanel.add(new JLabel("计划时长（天）："));
        planDurationField = new JTextField(10);
        formPanel.add(planDurationField);
        formPanel.add(new JLabel("研究员ID："));
        researcherIdField = new JTextField(10);
        formPanel.add(researcherIdField);
        // 第五行
        formPanel.add(new JLabel("分配时间："));
        distributeDateSpinner = new JSpinner(new SpinnerDateModel());
        distributeDateSpinner.setEditor(new JSpinner.DateEditor(distributeDateSpinner, "yyyy-MM-dd HH:mm:ss"));
        formPanel.add(distributeDateSpinner);
        formPanel.add(new JLabel("备注："));
        notesField = new JTextField(10);
        formPanel.add(notesField);

        // 按钮面板（已移除删除按钮）
        JPanel btnPanel = new JPanel();
        JButton addBtn = new JButton("添加");
        JButton updateBtn = new JButton("修改");
        JButton clearBtn = new JButton("清空");
        btnPanel.add(addBtn);
        btnPanel.add(updateBtn);
        btnPanel.add(clearBtn); // 仅保留添加、修改、清空，删除按钮已移除

        // 表单+按钮组装
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(formPanel, BorderLayout.NORTH);
        topPanel.add(btnPanel, BorderLayout.CENTER);
        add(topPanel, BorderLayout.NORTH);

        // ========== 中部：查询面板（核心优化：修改标签文字，明确结束日期含义） ==========
        JPanel queryPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        queryPanel.add(new JLabel("受试者ID："));
        querySubjectIdField = new JTextField(10);
        queryPanel.add(querySubjectIdField);
        queryPanel.add(new JLabel("药品ID："));
        queryDrugIdField = new JTextField(10);
        queryPanel.add(queryDrugIdField);
        // 优化标签：明确是“分配开始日期”
        queryPanel.add(new JLabel("分配开始日期（yyyy-MM-dd）："));
        queryStartDateField = new JTextField(12);
        queryPanel.add(queryStartDateField);
        // 优化标签：明确是“分配结束日期”（自动计算：分配时间+计划时长）
        queryPanel.add(new JLabel("分配结束日期（yyyy-MM-dd）："));
        queryEndDateField = new JTextField(12);
        queryPanel.add(queryEndDateField);
        JButton queryBtn = new JButton("多条件查询");
        queryPanel.add(queryBtn);
        add(queryPanel, BorderLayout.CENTER);

        // ========== 底部：表格（新增“分配结束日期”列，直观显示） ==========
        tableModel = new DefaultTableModel(
                new String[] { "分配ID", "药品ID", "受试者ID", "数量", "分配时间", "分配结束日期", "计划剂量", "计划频次", "计划时长", "研究员ID", "备注" },
                0);
        table = new JTable(tableModel);
        add(new JScrollPane(table), BorderLayout.SOUTH);

        // ========== 事件绑定 ==========
        // 添加
        addBtn.addActionListener(e -> {
            try {
                // 校验并获取数字字段（添加时也优化，避免同样问题）
                String quantityStr = quantityField.getText().trim();
                if (quantityStr.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "分配数量不能为空！", "提示", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                int quantity = Integer.parseInt(quantityStr);

                String planDosageStr = planDosageField.getText().trim();
                if (planDosageStr.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "计划剂量不能为空！", "提示", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                double planDosage = Double.parseDouble(planDosageStr);

                String planDurationStr = planDurationField.getText().trim();
                if (planDurationStr.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "计划时长不能为空！", "提示", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                int planDuration = Integer.parseInt(planDurationStr);

                Distribution dist = new Distribution();
                dist.setDistributionId(distIdField.getText().trim());
                dist.setDrugId(drugIdField.getText().trim());
                dist.setSubjectId(subjectIdField.getText().trim());
                dist.setQuantity(quantity);
                dist.setDistributeDate((Date) distributeDateSpinner.getValue());
                dist.setPlanDosage(planDosage);
                dist.setPlanFrequency(planFreqField.getText().trim());
                dist.setPlanDuration(planDuration);
                dist.setResearcherId(researcherIdField.getText().trim());
                dist.setNotes(notesField.getText().trim());

                // 校验核心字段
                if (dist.getDistributionId().isEmpty() || dist.getDrugId().isEmpty() || dist.getSubjectId().isEmpty()) {
                    JOptionPane.showMessageDialog(this, "分配ID、药品ID、受试者ID不能为空！", "提示", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                controller.addDistribution(dist);
                JOptionPane.showMessageDialog(this, "添加成功！");
                loadTable();
                clearForm();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "数量/剂量/时长需输入纯数字（不能有空格或字母）！", "错误", JOptionPane.ERROR_MESSAGE);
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
                // 1. 先获取并清理数字字段（去除空格，避免空值）
                String quantityStr = quantityField.getText().trim();
                if (quantityStr.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "分配数量不能为空！", "提示", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                int quantity;
                try {
                    quantity = Integer.parseInt(quantityStr);
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this, "分配数量必须是纯数字（不能有空格或字母）！", "错误", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                String planDosageStr = planDosageField.getText().trim();
                if (planDosageStr.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "计划剂量不能为空！", "提示", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                double planDosage;
                try {
                    planDosage = Double.parseDouble(planDosageStr);
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this, "计划剂量必须是纯数字（不能有空格或字母）！", "错误", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                String planDurationStr = planDurationField.getText().trim();
                if (planDurationStr.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "计划时长不能为空！", "提示", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                int planDuration;
                try {
                    planDuration = Integer.parseInt(planDurationStr);
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this, "计划时长必须是纯数字（不能有空格或字母）！", "错误", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                // 2. 封装数据
                Distribution dist = new Distribution();
                dist.setDistributionId(distIdField.getText().trim());
                dist.setDrugId(drugIdField.getText().trim());
                dist.setSubjectId(subjectIdField.getText().trim());
                dist.setQuantity(quantity);
                dist.setDistributeDate((Date) distributeDateSpinner.getValue());
                dist.setPlanDosage(planDosage);
                dist.setPlanFrequency(planFreqField.getText().trim());
                dist.setPlanDuration(planDuration);
                dist.setResearcherId(researcherIdField.getText().trim());
                dist.setNotes(notesField.getText().trim());

                // 3. 执行修改
                controller.updateDistribution(dist);
                JOptionPane.showMessageDialog(this, "修改成功！");
                loadTable();
                clearForm();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "修改失败：" + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            }
        });

        // 清空
        clearBtn.addActionListener(e -> clearForm());

        // 表格选中行填充表单（修复：数字字段去除空格，新增结束日期处理）
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0) {
                int row = table.getSelectedRow();
                // 填充普通字段
                distIdField.setText(((String) tableModel.getValueAt(row, 0)).trim());
                drugIdField.setText(((String) tableModel.getValueAt(row, 1)).trim());
                subjectIdField.setText(((String) tableModel.getValueAt(row, 2)).trim());
                planFreqField.setText(((String) tableModel.getValueAt(row, 7)).trim());
                researcherIdField.setText(((String) tableModel.getValueAt(row, 9)).trim());
                notesField.setText(((String) tableModel.getValueAt(row, 10)).trim());

                // 填充数字字段（去除空格，确保纯数字字符串）
                quantityField.setText(String.valueOf(tableModel.getValueAt(row, 3)).trim());
                planDosageField.setText(String.valueOf(tableModel.getValueAt(row, 6)).trim());
                // 计划时长：表格中显示“X天”，需要截取数字
                String planDurationStr = ((String) tableModel.getValueAt(row, 8)).replace("天", "").trim();
                planDurationField.setText(planDurationStr);

                // 日期格式化
                try {
                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                    Date date = sdf.parse((String) tableModel.getValueAt(row, 4));
                    distributeDateSpinner.setValue(date);
                } catch (Exception ex) {
                    distributeDateSpinner.setValue(new Date());
                }
            }
        });

        // 多条件查询（核心优化：支持分配结束日期筛选）
        queryBtn.addActionListener(e -> {
            String subjectId = querySubjectIdField.getText().trim();
            String drugId = queryDrugIdField.getText().trim();
            String startDate = queryStartDateField.getText().trim();
            String endDate = queryEndDateField.getText().trim();
            try {
                // 调用优化后的多条件查询方法（支持结束日期）
                List<Distribution> list = controller.queryDistributionsByMultiCondition(
                        subjectId, drugId, startDate, endDate);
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
        List<Distribution> list = controller.queryDistributions("");
        updateTable(list);
    }

    // 更新表格（核心优化：新增“分配结束日期”列，自动计算）
    private void updateTable(List<Distribution> list) {
        tableModel.setRowCount(0);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        for (Distribution dist : list) {
            // 计算分配结束日期：分配时间 + 计划时长天
            Date endDate = null;
            if (dist.getDistributeDate() != null && dist.getPlanDuration() != null) {
                long distributeTime = dist.getDistributeDate().getTime();
                long durationMs = (long) dist.getPlanDuration() * 24 * 60 * 60 * 1000; // 转换为毫秒
                endDate = new Date(distributeTime + durationMs);
            }

            tableModel.addRow(new Object[] {
                    dist.getDistributionId(),
                    dist.getDrugId(),
                    dist.getSubjectId(),
                    dist.getQuantity(),
                    dist.getDistributeDate() != null ? sdf.format(dist.getDistributeDate()) : "",
                    endDate != null ? sdf.format(endDate) : "", // 显示分配结束日期
                    dist.getPlanDosage(),
                    dist.getPlanFrequency(),
                    dist.getPlanDuration() + "天",
                    dist.getResearcherId(),
                    dist.getNotes() != null ? dist.getNotes() : ""
            });
        }
    }

    // 清空表单
    private void clearForm() {
        distIdField.setText("");
        drugIdField.setText("");
        subjectIdField.setText("");
        quantityField.setText("");
        planDosageField.setText("");
        planFreqField.setText("");
        planDurationField.setText("");
        researcherIdField.setText("");
        notesField.setText("");
        distributeDateSpinner.setValue(new Date());
    }
}