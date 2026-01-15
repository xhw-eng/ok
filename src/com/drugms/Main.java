package com.drugms;

import com.drugms.controller.SysUserController;
import com.drugms.model.SysUser;
import com.drugms.util.PermissionCheckUtil;
import com.drugms.view.*;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * 试验药物管理系统 - 主程序入口
 */
public class Main {
    // 全局当前登录用户
    private static SysUser currentLoginUser;
    private static final SysUserController userController = new SysUserController();

    public static void main(String[] args) {
        // 确保Swing界面在事件调度线程中运行
        SwingUtilities.invokeLater(Main::showLoginFrame);
    }

    /**
     * 显示登录窗口
     */
    private static void showLoginFrame() {
        JFrame loginFrame = new JFrame("试验药物管理系统 - 登录");
        loginFrame.setSize(400, 250);
        loginFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        loginFrame.setLocationRelativeTo(null); // 居中
        loginFrame.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10); // 组件间距

        // 1. 用户名输入框
        gbc.gridx = 0;
        gbc.gridy = 0;
        loginFrame.add(new JLabel("用户名："), gbc);
        JTextField tfUsername = new JTextField(20);
        gbc.gridx = 1;
        loginFrame.add(tfUsername, gbc);

        // 2. 密码输入框
        gbc.gridx = 0;
        gbc.gridy = 1;
        loginFrame.add(new JLabel("密  码："), gbc);
        JPasswordField tfPwd = new JPasswordField(20);
        gbc.gridx = 1;
        loginFrame.add(tfPwd, gbc);

        // 3. 登录按钮
        JButton btnLogin = new JButton("登录");
        gbc.gridx = 1;
        gbc.gridy = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        loginFrame.add(btnLogin, gbc);

        // 4. 登录按钮点击事件
        btnLogin.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // 获取输入并去空格
                String username = tfUsername.getText().trim();
                String password = new String(tfPwd.getPassword()).trim();

                // 空值校验
                if (username.isEmpty() || password.isEmpty()) {
                    JOptionPane.showMessageDialog(loginFrame, "用户名/密码不能为空！", "提示", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                // 调用登录方法
                SysUser loginUser = userController.login(username, password);
                if (loginUser != null) {
                    // 登录成功
                    currentLoginUser = loginUser;
                    loginFrame.dispose(); // 关闭登录窗口
                    showMainFrame(); // 打开主界面
                } else {
                    // 登录失败
                    JOptionPane.showMessageDialog(loginFrame, "用户名/密码错误！", "登录失败", JOptionPane.ERROR_MESSAGE);
                    tfPwd.setText(""); // 清空密码框
                }
            }
        });

        loginFrame.setVisible(true);
    }

    /**
     * 显示主界面（登录成功后调用）
     */
    private static void showMainFrame() {
        JFrame mainFrame = new JFrame("试验药物管理系统 - 主界面");
        mainFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        mainFrame.setExtendedState(JFrame.MAXIMIZED_BOTH); // 最大化
        mainFrame.setSize(1000, 800);
        mainFrame.setLocationRelativeTo(null);

        // 选项卡面板（核心界面）
        JTabbedPane tabbedPane = new JTabbedPane();

        // ========== 动态添加面板（按权限控制） ==========
        // 1. 药物信息管理：所有角色可见
        tabbedPane.addTab("药物信息管理", new DrugInfoPanel());

        // 2. 库存管理与预警：仅管理员/库管可见（权限编码：inventory:manage）
        if (PermissionCheckUtil.hasPermission(currentLoginUser.getRoleId(), "inventory:manage")) {
            tabbedPane.addTab("库存管理与预警", new InventoryPanel());
        }

        // 3. 分配记录管理：所有角色可见（权限编码：distribution:manage）
        if (PermissionCheckUtil.hasPermission(currentLoginUser.getRoleId(), "distribution:manage")) {
            tabbedPane.addTab("分配记录管理", new DistributionPanel());
        }

        // 4. 用药记录管理：所有角色可见
        tabbedPane.addTab("用药记录管理", new MedicationRecordPanel());

        // 5. 查询统计：所有角色可见
        tabbedPane.addTab("查询统计", new StatisticsPanel());

        // 6. 系统管理：仅管理员可见（权限编码：user:manage）
        if (PermissionCheckUtil.hasPermission(currentLoginUser.getRoleId(), "user:manage")) {
            tabbedPane.addTab("系统管理", new SysManagePanel());
        }

        // 添加选项卡到主窗口
        mainFrame.add(tabbedPane);
        mainFrame.setVisible(true);

        // 登录成功提示
        JOptionPane.showMessageDialog(mainFrame,
                "欢迎登录！\n用户名：" + currentLoginUser.getUsername() +
                        "\n姓名：" + currentLoginUser.getRealName() +
                        "\n角色：" + getRoleName(currentLoginUser.getRoleId()),
                "登录成功", JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * 辅助方法：根据角色ID获取角色名称
     */
    private static String getRoleName(int roleId) {
        return switch (roleId) {
            case 1 -> "系统管理员";
            case 2 -> "库管";
            case 3 -> "研究人员";
            default -> "未知角色";
        };
    }
}