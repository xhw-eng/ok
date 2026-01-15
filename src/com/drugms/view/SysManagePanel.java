package com.drugms.view;

import com.drugms.controller.SysUserController;
import com.drugms.util.BackupRestoreUtil;
import com.drugms.util.MD5Util;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * 系统管理面板
 */
public class SysManagePanel extends JPanel {
    private SysUserController userController = new SysUserController();

    public SysManagePanel() {
        this.setLayout(new BorderLayout());

        // 1. 用户管理区域
        JPanel userPanel = new JPanel();
        userPanel.setBorder(BorderFactory.createTitledBorder("用户管理"));
        userPanel.setLayout(new GridLayout(5, 2));

        // 用户名输入框
        JTextField tfUsername = new JTextField();
        userPanel.add(new JLabel("用户名："));
        userPanel.add(tfUsername);

        // 密码输入框
        JPasswordField tfPwd = new JPasswordField();
        userPanel.add(new JLabel("密码："));
        userPanel.add(tfPwd);

        // 真实姓名
        JTextField tfRealName = new JTextField();
        userPanel.add(new JLabel("真实姓名："));
        userPanel.add(tfRealName);

        // 角色选择（系统管理员/库管/研究人员）
        JComboBox<Integer> cbRole = new JComboBox<>(new Integer[] { 1, 2, 3 });
        cbRole.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected,
                    boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                int roleId = (Integer) value;
                String roleName = switch (roleId) {
                    case 1 -> "系统管理员";
                    case 2 -> "库管";
                    case 3 -> "研究人员";
                    default -> "";
                };
                setText(roleName);
                return this;
            }
        });
        userPanel.add(new JLabel("角色："));
        userPanel.add(cbRole);

        // 添加用户按钮
        JButton btnAddUser = new JButton("添加用户");
        btnAddUser.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String username = tfUsername.getText();
                String pwd = new String(tfPwd.getPassword());
                String realName = tfRealName.getText();
                int roleId = (Integer) cbRole.getSelectedItem();

                if (username.isEmpty() || pwd.isEmpty()) {
                    JOptionPane.showMessageDialog(null, "用户名/密码不能为空！");
                    return;
                }

                boolean success = userController.addUser(username, realName, pwd, roleId);
                if (success) {
                    JOptionPane.showMessageDialog(null, "用户添加成功！");
                    // 清空输入框
                    tfUsername.setText("");
                    tfPwd.setText("");
                    tfRealName.setText("");
                } else {
                    JOptionPane.showMessageDialog(null, "用户添加失败！");
                }
            }
        });
        userPanel.add(btnAddUser);

        // 2. 备份恢复区域
        JPanel backupPanel = new JPanel();
        backupPanel.setBorder(BorderFactory.createTitledBorder("数据备份与恢复"));
        backupPanel.setLayout(new FlowLayout());

        // 备份按钮
        JButton btnBackup = new JButton("手动备份");
        btnBackup.addActionListener(e -> {
            String backupFile = BackupRestoreUtil.backup();
            if (backupFile != null) {
                JOptionPane.showMessageDialog(null, "备份成功！文件路径：" + backupFile);
            } else {
                JOptionPane.showMessageDialog(null, "备份失败！");
            }
        });
        backupPanel.add(btnBackup);

        // // 恢复按钮
        // JButton btnRestore = new JButton("恢复数据");
        // btnRestore.addActionListener(e -> {
        // JFileChooser fileChooser = new JFileChooser();
        // int result = fileChooser.showOpenDialog(null);
        // if (result == JFileChooser.APPROVE_OPTION) {
        // String backupFile = fileChooser.getSelectedFile().getAbsolutePath();
        // boolean success = restoreFromFile(backupFile);
        // if (success) {
        // JOptionPane.showMessageDialog(null, "恢复成功！");
        // } else {
        // JOptionPane.showMessageDialog(null, "恢复失败！");
        // }
        // }
        // });
        // backupPanel.add(btnRestore);

        // 组装面板
        this.add(userPanel, BorderLayout.CENTER);
        this.add(backupPanel, BorderLayout.SOUTH);
    }

    /**
     * 尝试从指定备份文件恢复：优先通过反射调用 BackupRestoreUtil.restore(String)，
     * 若不存在则尝试无参 restore()，最后给出友好提示并返回 false。
     */
    private boolean restoreFromFile(String backupFile) {
        try {
            // 尝试调用 BackupRestoreUtil.restore(String)
            java.lang.reflect.Method m = BackupRestoreUtil.class.getMethod("restore", String.class);
            Object res = m.invoke(null, backupFile);
            if (res instanceof Boolean) {
                return (Boolean) res;
            }
        } catch (NoSuchMethodException ignored) {
            // 如果没有带参数的方法，继续尝试
        } catch (Exception ex) {
            ex.printStackTrace();
            return false;
        }

        try {
            // 尝试调用 BackupRestoreUtil.restore()
            java.lang.reflect.Method m2 = BackupRestoreUtil.class.getMethod("restore");
            Object res2 = m2.invoke(null);
            if (res2 instanceof Boolean) {
                return (Boolean) res2;
            }
        } catch (Exception ignored) {
        }

        JOptionPane.showMessageDialog(null, "无法调用备份恢复工具，请检查 BackupRestoreUtil 实现。");
        return false;
    }
}