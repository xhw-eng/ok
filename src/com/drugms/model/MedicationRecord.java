package com.drugms.model;

import java.util.Date;

/**
 * 用药记录实体类
 * 对应数据库表：medication_records
 * 用于封装临床试验中受试者用药记录的相关信息
 * 
 * @author 开发者标识（可自定义）
 * @date 2026-01-13
 */
public class MedicationRecord {
    /**
     * 用药记录ID（主键）
     * 对应数据库字段：record_id (VARCHAR(20))
     */
    private String recordId;

    /**
     * 关联的分配记录ID（外键）
     * 对应数据库字段：distribution_id (VARCHAR(20))
     * 关联distribution_records表的distribution_id字段
     */
    private String distributionId;

    /**
     * 实际用药时间
     * 对应数据库字段：take_date (DATETIME)
     */
    private Date takeDate;

    /**
     * 实际用药剂量
     * 对应数据库字段：dosage (DOUBLE)
     */
    private Double dosage;

    /**
     * 用药药物批次号
     * 对应数据库字段：batch_number (VARCHAR(50))
     */
    private String batchNumber;

    /**
     * 用药记录录入人
     * 对应数据库字段：operator (VARCHAR(50))
     */
    private String operator;

    /**
     * 受试者用药后不良反应描述
     * 对应数据库字段：reaction (TEXT)
     */
    private String reaction;

    /**
     * 无参构造方法
     * 用于反射实例化、JSON反序列化等场景
     */
    public MedicationRecord() {
    }

    /**
     * 获取用药记录ID
     * 
     * @return 用药记录ID字符串
     */
    public String getRecordId() {
        return recordId;
    }

    /**
     * 设置用药记录ID
     * 
     * @param recordId 用药记录ID字符串
     */
    public void setRecordId(String recordId) {
        this.recordId = recordId;
    }

    /**
     * 获取关联的分配记录ID
     * 
     * @return 分配记录ID字符串
     */
    public String getDistributionId() {
        return distributionId;
    }

    /**
     * 设置关联的分配记录ID
     * 
     * @param distributionId 分配记录ID字符串
     */
    public void setDistributionId(String distributionId) {
        this.distributionId = distributionId;
    }

    /**
     * 获取实际用药时间
     * 
     * @return 用药时间Date对象
     */
    public Date getTakeDate() {
        return takeDate;
    }

    /**
     * 设置实际用药时间
     * 
     * @param takeDate 用药时间Date对象
     */
    public void setTakeDate(Date takeDate) {
        this.takeDate = takeDate;
    }

    /**
     * 获取实际用药剂量
     * 
     * @return 用药剂量（Double类型）
     */
    public Double getDosage() {
        return dosage;
    }

    /**
     * 设置实际用药剂量
     * 
     * @param dosage 用药剂量（Double类型）
     */
    public void setDosage(Double dosage) {
        this.dosage = dosage;
    }

    /**
     * 获取用药药物批次号
     * 
     * @return 批次号字符串
     */
    public String getBatchNumber() {
        return batchNumber;
    }

    /**
     * 设置用药药物批次号
     * 
     * @param batchNumber 批次号字符串
     */
    public void setBatchNumber(String batchNumber) {
        this.batchNumber = batchNumber;
    }

    /**
     * 获取用药记录录入人
     * 
     * @return 录入人姓名/ID字符串
     */
    public String getOperator() {
        return operator;
    }

    /**
     * 设置用药记录录入人
     * 
     * @param operator 录入人姓名/ID字符串
     */
    public void setOperator(String operator) {
        this.operator = operator;
    }

    /**
     * 获取受试者用药后不良反应描述
     * 
     * @return 不良反应文本字符串
     */
    public String getReaction() {
        return reaction;
    }

    /**
     * 设置受试者用药后不良反应描述
     * 
     * @param reaction 不良反应文本字符串
     */
    public void setReaction(String reaction) {
        this.reaction = reaction;
    }
}