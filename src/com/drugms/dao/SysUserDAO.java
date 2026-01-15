package com.drugms.dao;

import com.drugms.model.SysUser;
import java.util.List;

/**
 * 系统用户DAO接口（定义增删改查方法）
 */
public interface SysUserDAO {
    /**
     * 新增用户
     * 
     * @param user 用户对象
     * @return 是否成功
     */
    boolean insert(SysUser user);

    /**
     * 根据用户ID查询
     * 
     * @param userId 用户ID
     * @return 用户对象
     */
    SysUser getById(int userId);

    /**
     * 根据用户名查询（登录校验用）
     * 
     * @param username 用户名
     * @return 用户对象
     */
    SysUser getByUsername(String username);

    /**
     * 更新用户信息
     * 
     * @param user 用户对象
     * @return 是否成功
     */
    boolean update(SysUser user);

    /**
     * 查询所有用户（仅显示启用的）
     * 
     * @return 用户列表
     */
    List<SysUser> listAll();
}