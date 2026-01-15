package com.drugms.model;

import java.util.Date;

/**
 * 操作日志实体类（对应sys_oper_log表）
 */
public class SysOperLog {
    private Integer logId; // 日志ID
    private Integer userId; // 操作人ID
    private Date operTime; // 操作时间
    private String operType; // 操作类型：增/删/改/查
    private String operObjId; // 操作对象ID（如药物ID D001）
    private String operResult; // 操作结果：成功/失败
    private String operDesc; // 操作描述
    private Integer isDeleted; // 0可删 1已删 2关键操作（不可删）

    // 无参构造
    public SysOperLog() {
    }

    // getter和setter（必须有，DAO层要赋值）
    public Integer getLogId() {
        return logId;
    }

    public void setLogId(Integer logId) {
        this.logId = logId;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public Date getOperTime() {
        return operTime;
    }

    public void setOperTime(Date operTime) {
        this.operTime = operTime;
    }

    public String getOperType() {
        return operType;
    }

    public void setOperType(String operType) {
        this.operType = operType;
    }

    public String getOperObjId() {
        return operObjId;
    }

    public void setOperObjId(String operObjId) {
        this.operObjId = operObjId;
    }

    public String getOperResult() {
        return operResult;
    }

    public void setOperResult(String operResult) {
        this.operResult = operResult;
    }

    public String getOperDesc() {
        return operDesc;
    }

    public void setOperDesc(String operDesc) {
        this.operDesc = operDesc;
    }

    public Integer getIsDeleted() {
        return isDeleted;
    }

    public void setIsDeleted(Integer isDeleted) {
        this.isDeleted = isDeleted;
    }
}