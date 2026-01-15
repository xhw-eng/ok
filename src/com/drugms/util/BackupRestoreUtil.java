package com.drugms.util;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 数据备份工具类（仅保留备份功能，移除恢复功能）
 */
public class BackupRestoreUtil {
    // ========== 仅需修改这2处！！！ ==========
    private static final String DB_PWD = "123456"; // 替换成你的MySQL真实密码
    private static final String MYSQLDUMP_PATH = "C:\\Program Files\\MySQL\\MySQL Server 8.0\\bin\\mysqldump.exe";
    // ========== 以下配置无需修改 ==========
    private static final String DB_HOST = "localhost";
    private static final String DB_PORT = "3306";
    private static final String DB_NAME = "drug_management_system";
    private static final String DB_USER = "root";
    private static final String BACKUP_PATH = "D:/gogogo/backup/";

    /**
     * 手动备份数据库（适配PowerShell+路径空格，功能完整）
     * 
     * @return 备份文件路径（成功返回路径，失败返回null）
     */
    public static String backup() {
        // 生成唯一备份文件名（时间戳+数据库名）
        String fileName = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date()) + "_drugms.sql";
        String backupFile = BACKUP_PATH + fileName;

        // 1. 自动创建备份文件夹（不存在则创建）
        File backupDir = new File(BACKUP_PATH);
        if (!backupDir.exists()) {
            backupDir.mkdirs();
            System.out.println("✅ 创建备份文件夹成功：" + BACKUP_PATH);
        }

        // 2. 构建PowerShell备份命令（适配空格路径，避免拆分）
        List<String> command = new ArrayList<>();
        command.add("powershell");
        command.add("-Command");
        command.add(String.format(
                "& '%s' -h%s -P%s -u%s -p%s --default-character-set=utf8 %s | Out-File -FilePath '%s' -Encoding utf8",
                MYSQLDUMP_PATH, DB_HOST, DB_PORT, DB_USER, DB_PWD, DB_NAME, backupFile));

        try {
            // 3. 执行备份命令（ProcessBuilder更稳定）
            ProcessBuilder pb = new ProcessBuilder(command);
            pb.redirectErrorStream(true);
            Process process = pb.start();

            // 4. 读取输出（忽略密码警告，只显示关键错误）
            BufferedReader br = new BufferedReader(new InputStreamReader(process.getInputStream(), "GBK"));
            StringBuilder output = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) {
                if (!line.contains("Warning: Using a password on the command line interface can be insecure")) {
                    output.append(line).append("\n");
                }
            }

            // 5. 校验备份结果
            int exitCode = process.waitFor();
            if (exitCode == 0) {
                File backupFileObj = new File(backupFile);
                // 确保文件生成且非空（避免空文件）
                if (backupFileObj.exists() && backupFileObj.length() > 0) {
                    System.out.println("✅ 备份成功！文件路径：" + backupFile);
                    return backupFile;
                } else {
                    System.err.println("❌ 备份失败：文件生成失败或为空");
                    return null;
                }
            } else {
                System.err.println("❌ 备份失败！退出码：" + exitCode);
                System.err.println("失败原因：" + output);
                return null;
            }
        } catch (IOException | InterruptedException e) {
            System.err.println("❌ 备份异常：" + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    // 测试备份功能（仅保留备份测试）
    public static void main(String[] args) {
        String backupFile = backup();
        System.out.println("备份最终结果：" + (backupFile == null ? "失败" : "成功，文件：" + backupFile));
    }
}