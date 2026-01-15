package com.drugms.dao;

import com.drugms.model.SysOperLog;
import java.util.List;

/**
 * 操作日志DAO接口（定义增删改查方法）
 */
public interface SysOperLogDAO {
    /**
     * 新增日志
     * 
     * @param log 日志对象
     * @return 是否成功
     */
    boolean insert(SysOperLog log);

    /**
     * 根据ID查询日志
     * 
     * @param logId 日志ID
     * @return 日志对象
     */
    SysOperLog getById(int logId);

    /**
     * 更新日志（仅用于逻辑删除）
     * 
     * @param log 日志对象
     * @return 是否成功
     */
    boolean update(SysOperLog log);

    /**
     * 查询所有日志（过滤已删除的）
     * 
     * @return 日志列表
     */
    List<SysOperLog> listAll();
}