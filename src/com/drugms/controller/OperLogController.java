package com.drugms.controller;

import com.drugms.dao.SysOperLogDAO;
import com.drugms.dao.impl.SysOperLogDAOImpl; // 新增导入
import com.drugms.model.SysOperLog;

import java.util.Date;

/**
 * 操作日志控制器
 */
public class OperLogController {
    // 修正：实例化DAO实现类，而不是接口
    private SysOperLogDAO logDAO = new SysOperLogDAOImpl();

    /**
     * 记录操作日志
     * 
     * @param userId     操作人ID
     * @param operType   操作类型（增/删/改/查）
     * @param operObjId  操作对象ID（如D001）
     * @param operResult 操作结果（成功/失败）
     * @param isKeyOper  是否关键操作（true=不可删 false=可删）
     */
    public void addLog(int userId, String operType, String operObjId,
            String operResult, boolean isKeyOper) {
        SysOperLog log = new SysOperLog();
        log.setUserId(userId);
        log.setOperType(operType);
        log.setOperObjId(operObjId);
        log.setOperResult(operResult);
        // 关键操作标记为2（不可删），普通操作标记为0
        log.setIsDeleted(isKeyOper ? 2 : 0);
        logDAO.insert(log);
    }

    /**
     * 删除日志（仅允许删除非关键操作日志）
     * 
     * @param logId 日志ID
     * @return 是否成功
     */
    public boolean deleteLog(int logId) {
        SysOperLog log = logDAO.getById(logId);
        if (log == null || log.getIsDeleted() == 2) {
            return false; // 关键日志不可删
        }
        log.setIsDeleted(1); // 逻辑删除
        return logDAO.update(log);
    }
}