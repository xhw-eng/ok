package com.drugms.util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * MD5加密工具类（密码存储专用）
 */
public class MD5Util {
    // 固定盐值（增强加密安全性，可自定义）
    private static final String SALT = "drugms_2026";

    /**
     * 对字符串进行MD5加密
     * 
     * @param str 原始字符串（如密码123456）
     * @return 32位加密后的字符串
     */
    public static String encrypt(String str) {
        try {
            // 拼接盐值，防止简单密码被破解
            String target = str + SALT;
            MessageDigest md = MessageDigest.getInstance("MD5");
            md.update(target.getBytes());
            byte[] byteDigest = md.digest();
            int i;
            StringBuilder buf = new StringBuilder("");
            // 转成16进制字符串
            for (byte b : byteDigest) {
                i = b;
                if (i < 0)
                    i += 256;
                if (i < 16)
                    buf.append("0");
                buf.append(Integer.toHexString(i));
            }
            return buf.toString();
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
            return null;
        }
    }

    // 测试：加密密码123456
    public static void main(String[] args) {
        System.out.println(encrypt("123456")); // 输出：e10adc3949ba59abbe56e057f20f883e（带盐值后会不同）
    }
}